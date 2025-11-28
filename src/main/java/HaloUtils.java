import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import cn.hutool.http.HttpUtil;
import cn.hutool.http.Method;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.github.promeg.pinyinhelper.Pinyin;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * halo工具
 */
public class HaloUtils {

    private static final String host = "https://gpg123.vip";

    // halo-token
    private static final String token = "pat_eyJraWQiOiJQY295UTRKR1VIYVVtYTUxRlFSZG53MTlLQlhLUkxQQi13SHVCazROVmM4IiwiYWxnIjoiUlMyNTYifQ.eyJpc3MiOiJodHRwOi8vbG9jYWxob3N0OjgwOTAvIiwic3ViIjoiZ2FvcHVndWFuZyIsImlhdCI6MTc2NDE2MTgxNywianRpIjoiNDY4ZjE0ZTEtNjk3Yy00ZjRkLTEwM2MtM2Y5Njg2NjVlYTc3IiwicGF0X25hbWUiOiJwYXQtdno0Y3Nqb2sifQ.aT8E6XlXLQggjEfFVQLGT9g2o1-7V_ApwTtA5ObkjjK6q2nEegSdhCWImDHKrOHaVSOkxbgMPgab97VgRzCyrUymA60o8Lzrqw3mtXJv-Pnhf0CcNBKTUXmrfcU5Ek9f8U-po3z8AH5vKjUHcKaH54Q9hMgm8KZRlWvBpTbtx7S4iAXDqlV72asBixVmR0zW7bLBqUmByii3yTxlZ74AbSNI9enRbaTrit7sIGwr8rW31aawtXtXsBlrawsHaYpbuexUF7f1c87bauWt1QbUOuAjkbwYkXebCpw7-sy9Zo4HCYy84wtAI_dTAnfKR6lwuMjsX9Z-YuhVmXhWZfr_ha72DYMMdo9o_1fOBKJVZ96z2m1m2WqvG797WLgmVtSOCCuTrk9N17vX_SW6ReRPUylwrf4btZ2egvj6yQm0M_NM28BhDOPiFluOy_V7SOozbHL5vafa1w-38L1VPF2weKqAtlsdZu8XCDFPRQ349GbGboIiWipX76SMqavvZUrXGKiOSsXbSQRPClVWYPjsSrkRJxHFVAzarRkW4LsccEN9-gcyjgWMItGmjWmgA18lRpxVof6RyRNZmtiUhqnhjdA-m9M-wGQOHPgv1vk-ygtWXZ6Td9ad-9VhoQ1zlqF9TiA1Jv2A4VQAKhNo-fvDv96iCfQNQ2K1Q3WFCEpL-Sw";

    // 本地markdown文件夹位置
    private static final String markdownPath = "/Volumes/gaopuguang/project/my-gitbook/docs";

    // 本地扫描忽略的文件
    private static final String[] ignoreFiles = new String[]{"index.md", "about.md", "example.md"};

    // 模版位置
    private static final String saveTemplatePath = "/Volumes/gaopuguang/project/halo-sync/src/main/resources/saveTemplate.json";

    // 编辑器名称-根据自己使用的进行修改
    private static final String editor = "stackedit";

    /**
     * 新增
     */
    public static void save(JSONObject jsonObject) {
        HttpRequest request = HttpUtil.createRequest(Method.POST, host + "/apis/api.console.halo.run/v1alpha1/posts");
        request.header("Authorization", "Bearer " + token);
        request.header("Content-Type", "application/json");
        request.body(JSONUtil.toJsonStr(jsonObject));
        HttpResponse response = request.execute();
        System.out.println(response.body());
    }


    /**
     * 获取文章内容
     */
    public static HaloHeadContent content(String id) {
        HttpRequest request = HttpUtil.createRequest(Method.GET, host + "/apis/api.console.halo.run/v1alpha1/posts/" + id + "/head-content");
        request.header("Authorization", "Bearer " + token);
        request.header("Content-Type", "application/json");
        HttpResponse response = request.execute();
        JSONObject jsonObject = JSONUtil.parseObj(response.body());
        return JSONUtil.toBean(jsonObject.toString(), HaloHeadContent.class);
    }

    /**
     * 获取文章详情、属性等
     */
    public static JSONObject info(String id) {
        HttpRequest request = HttpUtil.createRequest(Method.GET, host + "/apis/content.halo.run/v1alpha1/posts/" + id);
        request.header("Authorization", "Bearer " + token);
        request.header("Content-Type", "application/json");
        HttpResponse response = request.execute();
        return JSONUtil.parseObj(response.body());
    }

    /**
     * 更新
     */
    public static void update(String id, String raw) {
        HttpRequest request = HttpUtil.createRequest(Method.PUT, host + "/apis/api.console.halo.run/v1alpha1/posts/" + id + "/content");
        request.header("Authorization", "Bearer " + token);
        request.header("Content-Type", "application/json");
        JSONObject jsonObject = new JSONObject();
        // 类型
        jsonObject.put("rawType", "markdown");
        // 内容
        jsonObject.put("raw", raw);
        request.body(JSONUtil.toJsonStr(jsonObject));
        HttpResponse response = request.execute();
        System.out.println(response.body());
    }

    /**
     * 发布
     */
    public static void publish(String id) {
        HttpRequest request = HttpUtil.createRequest(Method.PUT, host + "/apis/api.console.halo.run/v1alpha1/posts/" + id + "/publish");
        request.charset(StandardCharsets.UTF_8);
        request.header("Authorization", "Bearer " + token);
        HttpResponse response = request.execute();
        System.out.println(response.body());
    }

    /**
     * 更新title
     */
    public static void updateTitle(String id, String title, JSONObject body) {
        JSONObject spec = body.getJSONObject("spec");
        spec.put("title", title);
        body.put("spec", spec);
        HttpRequest httpRequest = HttpUtil.createRequest(Method.PUT, host + "/apis/content.halo.run/v1alpha1/posts/" + id);
        httpRequest.body(JSONUtil.toJsonStr(body));
        httpRequest.header("Authorization", "Bearer " + token);
        httpRequest.header("Content-Type", "application/json");
        HttpResponse response = httpRequest.execute();
        System.out.println(response.body());
    }

    /*
     * 源文件
     */
    public static List<FileIndex> localFiles() {
        List<File> files = FileUtil.loopFiles(markdownPath);
        // 转换排除名单为Set
        Set<String> excludeSet = new HashSet<>(Arrays.asList(ignoreFiles));
        // 创建一个新列表来存放过滤后的结果
        List<FileIndex> filteredList = new ArrayList<>();
        // 遍历原始列表
        for (File file : files) {
            //System.out.println(file.hashCode());
            String fileName = file.getName();
            // 判断条件：不是隐藏文件且不在排除名单中
            if (!fileName.startsWith(".") && !excludeSet.contains(fileName) && fileName.endsWith(".md")) {
                FileIndex fileIndex = new FileIndex();
                fileIndex.setName(fileName);
                fileIndex.setHasCode(String.valueOf(file.hashCode()));
                fileIndex.setFilePath(file.getPath());
                fileIndex.setTitle(fileName.replace(".md", ""));
                // 符合条件的文件加入新列表
                filteredList.add(fileIndex);
            }
        }
        return filteredList;
    }

    /**
     * 查询文章list
     * @return r
     */
    public static List<HaloIndex> list() {
        HttpRequest request = HttpUtil.createRequest(Method.GET, host + "/apis/api.console.halo.run/v1alpha1/posts?page=1&size=1000");
        request.charset(StandardCharsets.UTF_8);
        request.header("Authorization", "Bearer " + token);
        // 确保Content-Type设置正确
        request.header("Content-Type", "application/json");
        HttpResponse response = request.execute();
        JSONObject jsonObject = JSONUtil.parseObj(response.body());
        JSONArray items = jsonObject.getJSONArray("items");

        // 结果集
        List<HaloIndex> list = new ArrayList<>();
        items.forEach(item -> {
            JSONObject itemJson = (JSONObject) item;
            JSONObject post = itemJson.getJSONObject("post");
            JSONObject spec = post.getJSONObject("spec");
            JSONObject metadata = post.getJSONObject("metadata");
            String title = spec.getStr("title");
            if (!"未命名文章".equals(title) || StrUtil.isBlank(title)) {
                HaloIndex haloIndex = new HaloIndex();
                haloIndex.setHaloTitle(title);
                haloIndex.setHaloId(String.valueOf(metadata.get("name")));
                list.add(haloIndex);
            }
        });
        return list;
    }

    /**
     * 创建保存请求时的模版
     */
    public static JSONObject createSaveRequestTemplate(String id, String title, String contentRaw, Boolean publish) {
        // 读取模版文件
        JSONObject body = JSONUtil.readJSONObject(new File(saveTemplatePath), StandardCharsets.UTF_8);

        // 关键参数替换
        String slug = Pinyin.toPinyin(title, "-").toUpperCase();

        // 设置文章内容
        JSONObject content = body.getJSONObject("content");
        content.put("raw", contentRaw);
        content.put("rawType", "markdown");

        // 设置标题、id、editor等
        JSONObject post = body.getJSONObject("post");
        JSONObject spec = post.getJSONObject("spec");
        JSONObject metadata = post.getJSONObject("metadata");
        JSONObject annotations = metadata.getJSONObject("annotations");
        // 设置编辑器 content.halo.run/preferred-editor是编辑器名称（如果使用其他编辑器请修改）
        annotations.put("content.halo.run/preferred-editor", editor);
        metadata.put("annotations", annotations);
        metadata.put("name", id);
        // 设置标题
        spec.put("title", title);
        //
        spec.put("slug", slug);
        // 是否发布
        spec.put("publish", publish);
        post.put("metadata", metadata);
        post.put("spec", spec);
        body.put("post", post);
        body.put("content", content);
        return body;
    }

}
