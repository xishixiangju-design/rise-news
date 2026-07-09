package com.rise.news.component;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.rise.news.entity.Category;
import com.rise.news.entity.Comment;
import com.rise.news.entity.News;
import com.rise.news.entity.User;
import com.rise.news.mapper.UserMapper;
import com.rise.news.service.CategoryService;
import com.rise.news.service.CommentService;
import com.rise.news.service.NewsService;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UserMapper userMapper;
    private final CategoryService categoryService;
    private final NewsService newsService;
    private final CommentService commentService;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        System.out.println("====== 开始初始化数据库数据 ======");

        User adminUser = userMapper.selectOne(new QueryWrapper<User>().eq("email", "admin@test.com"));
        if (adminUser == null) {
            adminUser = new User();
            adminUser.setEmail("admin@test.com");
            adminUser.setPasswordHash(passwordEncoder.encode("123456"));
            adminUser.setNickname("RiseAdmin");
            adminUser.setIsPaid(1);
            adminUser.setRole("ADMIN");
            adminUser.setCreatedAt(LocalDateTime.now());
            adminUser.setUpdatedAt(LocalDateTime.now());
            userMapper.insert(adminUser);
            System.out.println("管理员账号创建成功：admin@test.com");
        }

        User normalUser = userMapper.selectOne(new QueryWrapper<User>().eq("email", "user@test.com"));
        if (normalUser == null) {
            normalUser = new User();
            normalUser.setEmail("user@test.com");
            normalUser.setPasswordHash(passwordEncoder.encode("123456"));
            normalUser.setNickname("RiseUser");
            normalUser.setIsPaid(0);
            normalUser.setRole("USER");
            normalUser.setCreatedAt(LocalDateTime.now());
            normalUser.setUpdatedAt(LocalDateTime.now());
            userMapper.insert(normalUser);
            System.out.println("普通账号创建成功：user@test.com");
        }

        if (categoryService.count() == 0) {
            List<String> categoryNames = Arrays.asList("国内", "国際", "経済", "エンタメ", "IT", "科学", "スポーツ");
            for (String name : categoryNames) {
                Category cat = new Category();
                cat.setName(name);
                cat.setCreatedAt(LocalDateTime.now());
                cat.setUpdatedAt(LocalDateTime.now());
                categoryService.save(cat);
            }
            System.out.println("新闻分类初始化成功！");
        }

        if (newsService.count() == 0) {
            List<Category> categories = categoryService.list();
            for (int i = 1; i <= 10; i++) {
                News news = new News();
                news.setCategoryId(categories.get(i % categories.size()).getId());
                news.setTitle("テストニュースタイトル " + i + " - 日本の最新動向について");
                news.setSummary("これはテストニュースの要約です。重要な情報がここに表示されます。");
                news.setContent("<p>これはテストニュースの詳細な内容です。改行やHTMLタグもサポートされています。</p><p>第二段落です。詳細な説明が続きます。</p>");
                news.setAuthorId(adminUser.getId());
                news.setCoverImg("https://picsum.photos/id/" + (10 + i) + "/600/350");
                news.setStatus("PUBLISHED");
                news.setViewCount((long)(i * 100));
                news.setLikeCount((long)(i * 10));
                news.setCreatedAt(LocalDateTime.now().minusHours(i));
                news.setUpdatedAt(LocalDateTime.now().minusHours(i));
                newsService.save(news);

                Comment c1 = new Comment();
                c1.setNewsId(news.getId());
                c1.setUserId(normalUser.getId());
                c1.setContent("この記事はとても参考になりました！");
                c1.setLikeCount(5);
                c1.setDislikeCount(0);
                c1.setCreatedAt(LocalDateTime.now());
                c1.setUpdatedAt(LocalDateTime.now());
                commentService.save(c1);

                Comment c2 = new Comment();
                c2.setNewsId(news.getId());
                c2.setUserId(adminUser.getId());
                c2.setContent("ありがとうございます。");
                c2.setParentId(c1.getId());
                c2.setLikeCount(10);
                c2.setDislikeCount(1);
                c2.setCreatedAt(LocalDateTime.now());
                c2.setUpdatedAt(LocalDateTime.now());
                commentService.save(c2);
            }
            System.out.println("新闻与评论初始化成功！");
        }
        System.out.println("====== 数据初始化结束 ======");
    }
}
