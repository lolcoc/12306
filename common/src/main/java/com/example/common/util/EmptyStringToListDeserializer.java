package com.example.common.util;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.annotation.JacksonStdImpl;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * @author lifei
 * @date 2026/5/9
 * 自定义Jackson的JSON数组解析器，将空字符串解析为空列表而不是抛出异常
 * 适用于JSON数组字段为空字符串的情况
 */
@JacksonStdImpl
public class EmptyStringToListDeserializer extends JsonDeserializer<List<String>> {

    @Override
    public List<String> deserialize(JsonParser jsonParser, DeserializationContext deserializationContext) throws IOException {
        String value = jsonParser.getValueAsString();

        // 如果是空字符串，返回空列表而不是抛出异常
        if (value == null || value.trim().isEmpty()) {
            return new ArrayList<>();
        }

        // 正常解析JSON数组
        return jsonParser.readValueAs(List.class);
    }
}

