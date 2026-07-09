package com.rise.news.component;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.rise.news.entity.Category;
import com.rise.news.entity.News;
import com.rise.news.service.CategoryService;
import com.rise.news.service.NewsService;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

// @Component  // 注释掉该注解，防止每次启动项目时自动执行数据生成
public class TestNewsSeeder implements ApplicationRunner {

    private final NewsService newsService;
    private final CategoryService categoryService;

    public TestNewsSeeder(NewsService newsService, CategoryService categoryService) {
        this.newsService = newsService;
        this.categoryService = categoryService;
    }

    @Override
    public void run(ApplicationArguments args) throws Exception {
        long count = newsService.count();
        if (count < 10) {
            System.out.println("Starting to seed test news data...");
            seedData();
            System.out.println("Finished seeding test news data.");
        }
    }

    private void seedData() {
        // Define exact mapping between category names and keywords
        String[] categoryNames = {"体育", "科技", "天气", "财经", "科技", "汽车"};
        String[] keywords = {"奥运", "科技", "天气", "股市", "AI", "新能源"};
        String[] contents = {
                "这是关于巴黎奥运会的一篇详细报道，包含了比赛的各种细节与中国队的夺金时刻。",
                "最新科技产品的发布会吸引了全球目光，多家科技巨头展示了下一代终端设备。",
                "周末天气预报显示将有大雨及强对流天气，请广大市民注意防范并减少外出。",
                "今日股市大涨，上证指数突破新高，许多投资者表示乐观并加仓入市。",
                "AI 技术在各行各业的应用越来越广泛，特别是大模型的发展带来了生成式AI的革命。",
                "新能源汽车销量再创新高，国产新势力品牌市场份额进一步扩大，前景广阔。"
        };

        List<Long> categoryIds = new ArrayList<>();
        for (String catName : categoryNames) {
            LambdaQueryWrapper<Category> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(Category::getName, catName);
            Category category = categoryService.getOne(wrapper, false);
            if (category == null) {
                category = new Category();
                category.setName(catName);
                category.setCreatedAt(LocalDateTime.now());
                categoryService.save(category);
            }
            categoryIds.add(category.getId());
        }

        List<News> testNewsList = new ArrayList<>();
        
        for (int i = 0; i < 30; i++) {
            News news = new News();
            // Assign sequentially to ensure at least some coverage
            int index = i % keywords.length;
            String keyword = keywords[index];
            Long categoryId = categoryIds.get(index);
            
            news.setTitle(keyword + "相关测试报道 - 第" + (i + 1) + "篇");
            news.setCategoryId(categoryId);
            news.setSummary("这是一篇关于" + keyword + "的测试新闻摘要，为您带来最新资讯。");
            news.setContent(contents[index] + " (深入报道详情见内文，编号：" + (i + 1) + ")");
            news.setCoverImg("https://picsum.photos/seed/rise" + i + "/600/350");
            news.setAuthorId(1L); // Assuming user with ID 1 exists
            news.setViewCount((long) (Math.random() * 1000));
            news.setLikeCount((long) (Math.random() * 100));
            news.setStatus("PUBLISHED");
            news.setCreatedAt(LocalDateTime.now().minusDays((long) (Math.random() * 10)));
            news.setUpdatedAt(LocalDateTime.now());
            
            testNewsList.add(news);
        }
        
        newsService.saveBatch(testNewsList);
    }
}
