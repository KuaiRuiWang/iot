package com.carry.springbootinit.serviceDomin;

import cn.hutool.http.HttpRequest;
import com.alibaba.dashscope.aigc.multimodalconversation.MultiModalConversation;
import com.alibaba.dashscope.aigc.multimodalconversation.MultiModalConversationParam;
import com.alibaba.dashscope.aigc.multimodalconversation.MultiModalConversationResult;
import com.alibaba.dashscope.common.MultiModalMessage;
import com.alibaba.dashscope.common.Role;
import com.alibaba.dashscope.exception.NoApiKeyException;
import com.alibaba.dashscope.exception.UploadFileException;
import com.alibaba.dashscope.utils.JsonUtils;
import com.carry.springbootinit.controller.AiController;
import com.carry.springbootinit.model.entity.ImageEdit;
import com.carry.springbootinit.service.IImagEditService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

@Service
@Slf4j
public class AiServiceDomain {



    @Value("${aliApiKey}")
    private String apiKey;

    @Resource
    private IImagEditService imageEditService;

    public String imageEdit(Long id) {
        ImageEdit imageEdit = imageEditService.getById(id);
        String markedImageUrl = imageEdit.getMarkedImageUrl();
        return null;
    }

    public String imageByBase64(String base64) throws NoApiKeyException, UploadFileException {
        MultiModalConversation conv = new MultiModalConversation();
            MultiModalMessage userMessage = MultiModalMessage.builder().role(Role.USER.getValue())
                    .content(Arrays.asList(
                            Collections.singletonMap("image", base64),
                            Collections.singletonMap("text", "将图中有什么东西")
                    )).build();
            Map<String, Object> parameters = new HashMap<>();
            parameters.put("watermark", true);
            parameters.put("negative_prompt", "");
            MultiModalConversationParam param = MultiModalConversationParam.builder()
                    .apiKey(apiKey)
                    .model("qwen-vl-max-2025-08-13")
                    .messages(Collections.singletonList(userMessage))
                    .parameters(parameters)
                    .build();
            MultiModalConversationResult result = conv.call(param);
            System.out.println(JsonUtils.toJson(result));
            return result.getOutput().toString();
    }

    public String imagEditByGPT(AiController.Base64PostRequest base64PostRequest) {
        String url = base64PostRequest.getUrl();
        HashMap<String, String> paramMap = new HashMap<>();
        paramMap.put("base64", base64PostRequest.getBase64());
        String toJson = JsonUtils.toJson(paramMap);
        return HttpRequest.post(url)
                .body(toJson)
                .execute().body();
    }
}
