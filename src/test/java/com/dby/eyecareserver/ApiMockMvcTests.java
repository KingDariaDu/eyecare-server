package com.dby.eyecareserver;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * 接口层单元/集成测试（MockMvc）：不启动真实端口，直接走 Spring MVC 分发链 + 拦截器 + 真实 MySQL。
 * <p>每个用例标 @Transactional，测试结束自动回滚，不会污染 eyecare 库中的数据。</p>
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ApiMockMvcTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper om;

    /** 生成符合注册规则（3~20 位字母数字下划线）的唯一用户名 */
    private String uniqueUsername() {
        return "ut" + (System.currentTimeMillis() % 100000000L) + (int) (Math.random() * 90 + 10);
    }

    private JsonNode call(MockHttpServletRequestBuilder builder, String token) throws Exception {
        if (token != null) {
            builder.header("X-Token", token);
        }
        String body = mockMvc.perform(builder)
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
        return om.readTree(body);
    }

    private JsonNode postJson(String url, String json, String token) throws Exception {
        return call(post(url).contentType(MediaType.APPLICATION_JSON).content(json), token);
    }

    /** 注册一个普通用户并登录，返回 JWT */
    private String registerAndLogin(String username) throws Exception {
        String reg = "{\"username\":\"" + username + "\",\"password\":\"abc123456\",\"phone\":\"13800138000\",\"name\":\"自动化测试\"}";
        assertThat(postJson("/api/v1/auth/register", reg, null).path("code").asInt()).isZero();
        String login = "{\"username\":\"" + username + "\",\"password\":\"abc123456\"}";
        JsonNode r = postJson("/api/v1/auth/login", login, null);
        assertThat(r.path("code").asInt()).isZero();
        return r.path("data").path("token").asText();
    }

    @Test
    void register_login_me_flow() throws Exception {
        String username = uniqueUsername();
        String reg = "{\"username\":\"" + username + "\",\"password\":\"abc123456\",\"phone\":\"13800138000\"}";
        JsonNode registered = postJson("/api/v1/auth/register", reg, null);
        assertThat(registered.path("code").asInt()).isZero();
        // 响应里不能泄露 password / token 字段
        assertThat(registered.path("data").has("password")).isFalse();

        JsonNode login = postJson("/api/v1/auth/login",
                "{\"username\":\"" + username + "\",\"password\":\"abc123456\"}", null);
        assertThat(login.path("code").asInt()).isZero();
        String token = login.path("data").path("token").asText();
        assertThat(token).isNotBlank();

        JsonNode me = call(get("/api/v1/auth/me"), token);
        assertThat(me.path("code").asInt()).isZero();
        assertThat(me.path("data").path("username").asText()).isEqualTo(username);
        assertThat(me.path("data").path("role").asText()).isEqualTo("USER");
        assertThat(me.path("data").path("password").isMissingNode()).isTrue();

        // 不带令牌 → 业务码 401（不抛 HTTP 错误）
        JsonNode noToken = call(get("/api/v1/auth/me"), null);
        assertThat(noToken.path("code").asInt()).isEqualTo(401);
    }

    @Test
    void login_wrong_password_returns_400() throws Exception {
        String username = uniqueUsername();
        registerAndLogin(username);
        JsonNode bad = postJson("/api/v1/auth/login",
                "{\"username\":\"" + username + "\",\"password\":\"wrong-password\"}", null);
        assertThat(bad.path("code").asInt()).isEqualTo(400);
        assertThat(bad.path("msg").asText()).contains("用户名或密码错误");
    }

    @Test
    void normal_user_cannot_access_admin_list() throws Exception {
        String token = registerAndLogin(uniqueUsername());
        JsonNode r = call(get("/api/v1/appointments"), token);
        assertThat(r.path("code").asInt()).isEqualTo(403);
        assertThat(r.path("msg").asText()).contains("无权限");
    }

    @Test
    void appointment_rejects_past_date() throws Exception {
        String token = registerAndLogin(uniqueUsername());
        String yesterday = LocalDate.now().minusDays(1).toString();
        JsonNode r = postJson("/api/v1/appointments",
                "{\"examId\":1,\"appointmentTime\":\"" + yesterday + "\"}", token);
        assertThat(r.path("code").asInt()).isEqualTo(400);
        assertThat(r.path("msg").asText()).contains("今天");
    }

    @Test
    void appointment_duplicate_same_day_conflicts() throws Exception {
        String token = registerAndLogin(uniqueUsername());
        String day = LocalDate.now().plusDays(3).toString();
        String body = "{\"examId\":1,\"appointmentTime\":\"" + day + "\"}";
        JsonNode first = postJson("/api/v1/appointments", body, token);
        assertThat(first.path("code").asInt()).isZero();
        JsonNode second = postJson("/api/v1/appointments", body, token);
        assertThat(second.path("code").asInt()).isEqualTo(409);
        assertThat(second.path("msg").asText()).contains("重复预约");
    }

    @Test
    void result_requires_confirmed_appointment() throws Exception {
        String token = registerAndLogin(uniqueUsername());
        String day = LocalDate.now().plusDays(5).toString();
        JsonNode created = postJson("/api/v1/appointments",
                "{\"examId\":1,\"appointmentTime\":\"" + day + "\"}", token);
        assertThat(created.path("code").asInt()).isZero();
        int appointmentId = created.path("data").path("id").asInt();
        JsonNode r = postJson("/api/v1/results",
                "{\"appointmentId\":" + appointmentId + ",\"examId\":1,\"leftEye\":4.8,\"rightEye\":4.9}", token);
        assertThat(r.path("code").asInt()).isEqualTo(400);
        assertThat(r.path("msg").asText()).contains("已确认");
    }
}
