package com.carry.springbootinit.controller;

import com.carry.springbootinit.common.BaseResponse;
import com.carry.springbootinit.common.ErrorCode;
import com.carry.springbootinit.common.ResultUtils;
import com.carry.springbootinit.exception.BusinessException;
import com.carry.springbootinit.model.dto.postthumb.PostThumbAddRequest;
import com.carry.springbootinit.model.entity.User;
import com.carry.springbootinit.service.PostThumbService;
import com.carry.springbootinit.service.UserService;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;

/**
 * 帖子点赞接口
 *
* @author <a href="https://github.com/KuaiRuiWang">CarryWang</a>
 */
@RestController
@RequestMapping("/post_thumb")
@Slf4j
@Tag(name = "帖子点赞接口")
public class PostThumbController {

    @Resource
    private PostThumbService postThumbService;

    @Resource
    private UserService userService;

    /**
     * 点赞 / 取消点赞
     *
     * @param postThumbAddRequest
     * @param request
     * @return resultNum 本次点赞变化数
     */
    @PostMapping("/")
    @Operation(summary = "点赞/取消点赞帖子", description = "用户点赞或取消点赞帖子")
    public BaseResponse<Integer> doThumb(@RequestBody PostThumbAddRequest postThumbAddRequest,
            HttpServletRequest request) {
        if (postThumbAddRequest == null || postThumbAddRequest.getPostId() <= 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        // 登录才能点赞
        final User loginUser = userService.getLoginUser(request);
        long postId = postThumbAddRequest.getPostId();
        int result = postThumbService.doPostThumb(postId, loginUser);
        return ResultUtils.success(result);
    }

}
