package com.poetry.forum.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.poetry.forum.common.Result;
import com.poetry.forum.common.UserContext;
import com.poetry.forum.dto.request.UpdateUserRequest;
import com.poetry.forum.dto.response.PostListVO;
import com.poetry.forum.dto.response.PoemListVO;
import com.poetry.forum.dto.response.UploadResponse;
import com.poetry.forum.dto.response.UserInfoResponse;
import com.poetry.forum.dto.response.WorkListVO;
import com.poetry.forum.service.CollectionService;
import com.poetry.forum.service.FileService;
import com.poetry.forum.service.PostService;
import com.poetry.forum.service.UserService;
import com.poetry.forum.service.WorkService;
import com.poetry.forum.vo.UserRecommendVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.Valid;
import java.util.List;

/**
 * 用户控制器
 *
 * @author Poetry Forum Team
 * @since 2025-12-29
 */
@Slf4j
@RestController
@RequestMapping("/users")
@Validated
public class UserController {

    @Autowired
    private UserService userService;

    @Autowired
    private CollectionService collectionService;

    @Autowired
    private PostService postService;

    @Autowired
    private WorkService workService;

    @Autowired
    private FileService fileService;

    /**
     * 获取当前用户信息
     *
     * @return UserInfoResponse
     */
    @GetMapping("/me")
    public Result<UserInfoResponse> getMyInfo() {
        Long userId = UserContext.getUserId();

        log.info("获取当前用户信息: userId={}", userId);

        UserInfoResponse response = userService.getUserInfo(userId);

        return Result.success(response);
    }

    /**
     * 更新当前用户信息
     *
     * @param request 更新请求
     * @return Result
     */
    @PutMapping("/me")
    public Result<Void> updateMyInfo(@RequestBody @Valid UpdateUserRequest request) {
        Long userId = UserContext.getUserId();

        log.info("更新用户信息: userId={}", userId);

        userService.updateUser(userId, request);

        return Result.success(null);
    }

    /**
     * 上传头像
     *
     * @param file 头像文件
     * @return UploadResponse
     */
    @PostMapping("/me/avatar")
    public Result<UploadResponse> uploadAvatar(@RequestParam("file") MultipartFile file) {
        Long userId = UserContext.getUserId();

        log.info("上传头像: userId={}, filename={}, size={}",
                userId, file.getOriginalFilename(), file.getSize());

        // 上传文件到OSS
        String fileUrl = fileService.uploadAvatar(file);

        // 构建响应
        UploadResponse response = new UploadResponse();
        response.setUrl(fileUrl);
        response.setFilename(file.getOriginalFilename());
        response.setSize(file.getSize());
        // 从URL中提取key
        String key = fileUrl.substring(fileUrl.indexOf("/", 8) + 1);
        response.setKey(key);

        log.info("头像上传成功: userId={}, url={}", userId, fileUrl);

        return Result.success(response);
    }

    /**
     * 获取指定用户信息
     * 注意: 此映射会匹配所有路径,需要确保不会与特定路径冲突
     * 建议使用正则表达式限制只能匹配数字: /{id:\\d+}
     *
     * @param id 用户ID
     * @return UserInfoResponse
     */
    @GetMapping("/{id:\\d+}")
    public Result<UserInfoResponse> getUserInfo(@PathVariable Long id) {
        log.info("获取用户信息: userId={}", id);

        UserInfoResponse response = userService.getUserInfo(id);

        return Result.success(response);
    }

    /**
     * 获取我的收藏列表
     *
     * @param page 页码
     * @param pageSize 每页大小
     * @return 收藏的诗词列表
     */
    @GetMapping("/me/collections")
    public Result<Page<PoemListVO>> getMyCollections(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer pageSize) {
        Long userId = UserContext.getUserId();

        log.info("获取用户收藏列表: userId={}, page={}, pageSize={}", userId, page, pageSize);

        Page<PoemListVO> result = collectionService.getUserCollections(userId, page, pageSize);

        return Result.success(result);
    }

    /**
     * 获取我的帖子列表
     *
     * @param page 页码
     * @param pageSize 每页大小
     * @return 我的帖子列表
     */
    @GetMapping("/me/posts")
    public Result<Page<PostListVO>> getMyPosts(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer pageSize) {
        Long userId = UserContext.getUserId();

        log.info("获取我的帖子列表: userId={}, page={}, pageSize={}", userId, page, pageSize);

        // 构建查询请求
        com.poetry.forum.dto.request.PostQueryRequest request =
            new com.poetry.forum.dto.request.PostQueryRequest();
        request.setPage(page);
        request.setPageSize(pageSize);

        Page<PostListVO> result = postService.getMyPosts(userId, request);

        return Result.success(result);
    }

    /**
     * 获取我的作品列表
     *
     * @param page 页码
     * @param pageSize 每页大小
     * @return 我的作品列表
     */
    @GetMapping("/me/works")
    public Result<com.poetry.forum.common.PageResult<WorkListVO>> getMyWorks(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer pageSize) {
        Long userId = UserContext.getUserId();

        log.info("获取我的作品列表: userId={}, page={}, pageSize={}", userId, page, pageSize);

        com.poetry.forum.common.PageResult<WorkListVO> result =
            workService.getWorkList(userId, null, page, pageSize);

        return Result.success(result);
    }

    /**
     * 获取推荐诗友
     *
     * @return 推荐用户列表
     */
    @GetMapping("/recommendations")
    public Result<List<UserRecommendVO>> getRecommendations() {
        Long userId = UserContext.getUserId();

        log.info("获取推荐诗友: userId={}", userId);

        List<UserRecommendVO> recommendations = userService.getRecommendations(userId);

        return Result.success(recommendations);
    }
}