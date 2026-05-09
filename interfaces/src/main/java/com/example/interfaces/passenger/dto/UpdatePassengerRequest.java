 package com.example.interfaces.passenger.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 更新乘客请求 DTO
 *
 * @author lifei
 * @date 2026/3/19
 */
@Data
@Schema(description = "更新乘客请求")
public class UpdatePassengerRequest {

    @Schema(description = "乘客姓名", example = "张三")
    private String passengerName;

    @Schema(description = "证件类型", example = "ID_CARD")
    private String idType;

    @Schema(description = "证件号码", example = "110101199001011234")
    private String idNumber;

    @Schema(description = "手机号码", example = "13800138000")
    private String phone;

    @Schema(description = "乘客类型：0-成人，1-儿童，2-学生", example = "0")
    private Integer passengerType;
}
