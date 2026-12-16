USE eyecare;
ALTER TABLE `result` MODIFY COLUMN data text NULL COMMENT '扩展指标JSON（屈光度/眼轴/眼压等，可空）';
