package com.example.interfaces.ticket.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

/**
 * @author lifei
 * @date 2026/3/17
 */
@Data
public class GrabTicketDTO {
    @NotBlank(message = "车次号不能为空")
    private String trainNumber;

    @NotBlank(message = "出发站不能为空")
    private String fromStation;

    @NotBlank(message = "到达站不能为空")
    private String toStation;

    @NotNull(message = "出发日期不能为空")
    @FutureOrPresent(message = "出发日期必须是今天或未来时间")
    private LocalDate departDate;

    @NotBlank(message = "席别类型不能为空")
    private String seatType;

    @NotEmpty(message = "乘客列表不能为空")
    @Size(min = 1, max = 5, message = "乘客数量必须在1-5人之间")
    private List<Long> passengerIds;

    private String seatRequirement;
}
