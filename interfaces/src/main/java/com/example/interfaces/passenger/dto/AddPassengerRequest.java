 package com.example.interfaces.passenger.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 添加乘客请求 DTO
 *
 * @author lifei
 * @date 2026/3/19
 */
@Data
@Schema(description = "添加乘客请求")
public class AddPassengerRequest {

    @NotBlank(message = "乘客姓名不能为空")
    @Schema(description = "乘客姓名", example = "张三", required = true)
    private String passengerName;

    @Schema(description = "证件类型", example = "ID_CARD", defaultValue = "ID_CARD")
    private String idType;

    @NotBlank(message = "身份证号不能为空")
    @Schema(description = "证件号码", example = "110101199001011234", required = true)
    private String idNumber;

    @NotBlank(message = "手机号不能为空")
    @Schema(description = "手机号码", example = "13800138000", required = true)
    private String phone;

    @Schema(description = "乘客类型：0-成人，1-儿童，2-学生", example = "0", defaultValue = "0")
    private Integer passengerType;
}
