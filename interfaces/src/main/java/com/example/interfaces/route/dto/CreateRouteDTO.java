package com.example.interfaces.route.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

/**
 * @author lifei
 * @date 2026/3/17
 */
@Data
public class CreateRouteDTO {
    @NotBlank(message = "线路编码不能为空")
    private String routeCode;

    @NotBlank(message = "线路名称不能为空")
    private String routeName;

    @NotEmpty(message = "站点列表不能为空")
    private List<RouteStationRequest> stations;

    @Data
    public static class RouteStationRequest {
        private Long stationId;
        private String stationCode;
        private String stationName;
        private Integer orderIndex;
        private String arrivalTime;
        private String departureTime;
        private Integer stayDuration;
        private Integer distanceFromStart;
    }
}
