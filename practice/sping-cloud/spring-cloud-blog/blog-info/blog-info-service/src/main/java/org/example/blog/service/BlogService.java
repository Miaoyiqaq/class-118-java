package org.example.blog.service;

import org.example.blog.api.pojo.request.AddBlogInfoRequest;
import org.example.blog.api.pojo.request.UpBlogRequest;
import org.example.blog.api.pojo.response.BlogInfoResponse;

import java.util.List;

public interface BlogService {
    List<BlogInfoResponse> getList();

    BlogInfoResponse getBlogDeatil(Integer blogId);

    Boolean addBlog(AddBlogInfoRequest addBlogInfoRequest);

    Boolean update(UpBlogRequest upBlogRequest);

    Boolean delete(Integer blogId);
}
