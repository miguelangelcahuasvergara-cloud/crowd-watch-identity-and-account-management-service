package com.crowdwatch.iaam.infrastructure.clients.resources;

import java.util.List;
import java.util.Map;
import java.util.function.Function;

import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.Response.Status;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import lombok.extern.slf4j.Slf4j;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@ToString
@Slf4j
public class ResultClientResponse<T> {
    private T data;
    private String message;
    private List<String> errors;
    private Status httpStatus;

    @SuppressWarnings("unchecked")
    public static <T> T mapResponseData(
        Response response,
        Function<Map<String, Object>, T> mapper
    ) {
        ResultClientResponse<Map<String, Object>> result = response
            .readEntity(ResultClientResponse.class);
        return mapper.apply(result.getData());
    }

    @SuppressWarnings("unchecked")
    public static <T> List<T> mapResponseListData(
        Response response,
        Function<Map<String, Object>, T> mapper
    ) {
        log.info("Barm Response: {}", response);
        ResultClientResponse<List<Map<String, Object>>> result = response
            .readEntity(ResultClientResponse.class);
        log.info("Result: {}", result);
        var resultList = result.data;
        return resultList.stream().map(data -> mapper.apply(data)).toList();
    }
}
