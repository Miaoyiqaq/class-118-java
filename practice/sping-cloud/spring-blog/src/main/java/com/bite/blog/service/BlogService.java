package com.bite.blog.service;

import com.bite.blog.common.pojo.request.AddBlogInfoRequest;
import com.bite.blog.common.pojo.request.UpBlogRequest;
import com.bite.blog.common.pojo.response.BlogInfoResponse;

import java.util.List;

public interface BlogService {
    List<BlogInfoResponse> getList();

    BlogInfoResponse getBlogDeatil(Integer blogId);

    Boolean addBlog(AddBlogInfoRequest addBlogInfoRequest);

    Boolean update(UpBlogRequest upBlogRequest);

    Boolean delete(Integer blogId);
}
