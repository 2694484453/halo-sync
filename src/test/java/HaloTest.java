import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import cn.hutool.http.HttpUtil;
import cn.hutool.http.Method;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.github.promeg.pinyinhelper.Pinyin;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 *
 */
public class HaloTest {

    private static final String host = "https://gpg123.vip";

    private static final String token = "pat_eyJraWQiOiJQY295UTRKR1VIYVVtYTUxRlFSZG53MTlLQlhLUkxQQi13SHVCazROVmM4IiwiYWxnIjoiUlMyNTYifQ.eyJpc3MiOiJodHRwOi8vbG9jYWxob3N0OjgwOTAvIiwic3ViIjoiZ2FvcHVndWFuZyIsImlhdCI6MTc2NDE2MTgxNywianRpIjoiNDY4ZjE0ZTEtNjk3Yy00ZjRkLTEwM2MtM2Y5Njg2NjVlYTc3IiwicGF0X25hbWUiOiJwYXQtdno0Y3Nqb2sifQ.aT8E6XlXLQggjEfFVQLGT9g2o1-7V_ApwTtA5ObkjjK6q2nEegSdhCWImDHKrOHaVSOkxbgMPgab97VgRzCyrUymA60o8Lzrqw3mtXJv-Pnhf0CcNBKTUXmrfcU5Ek9f8U-po3z8AH5vKjUHcKaH54Q9hMgm8KZRlWvBpTbtx7S4iAXDqlV72asBixVmR0zW7bLBqUmByii3yTxlZ74AbSNI9enRbaTrit7sIGwr8rW31aawtXtXsBlrawsHaYpbuexUF7f1c87bauWt1QbUOuAjkbwYkXebCpw7-sy9Zo4HCYy84wtAI_dTAnfKR6lwuMjsX9Z-YuhVmXhWZfr_ha72DYMMdo9o_1fOBKJVZ96z2m1m2WqvG797WLgmVtSOCCuTrk9N17vX_SW6ReRPUylwrf4btZ2egvj6yQm0M_NM28BhDOPiFluOy_V7SOozbHL5vafa1w-38L1VPF2weKqAtlsdZu8XCDFPRQ349GbGboIiWipX76SMqavvZUrXGKiOSsXbSQRPClVWYPjsSrkRJxHFVAzarRkW4LsccEN9-gcyjgWMItGmjWmgA18lRpxVof6RyRNZmtiUhqnhjdA-m9M-wGQOHPgv1vk-ygtWXZ6Td9ad-9VhoQ1zlqF9TiA1Jv2A4VQAKhNo-fvDv96iCfQNQ2K1Q3WFCEpL-Sw";

    private static final String markdownPath = "/Volumes/gaopuguang/project/my-gitbook/docs";

    private static final String[] ignoreFiles = new String[]{"index.md", "about.md", "example.md"};

    private static final String dataFilePath = "/Volumes/gaopuguang/project/halo-sync/src/main/resources/data.json";

    private static final String saveTemplatePath = "/Volumes/gaopuguang/project/halo-sync/src/main/resources/saveTemplate.json";

    // 编辑器名称
    private static final String editor = "stackedit";

    @Test
    public void test() {
        //
        List<DataIndex> result = new ArrayList<>();

        // 准备markdown文件集
        List<FileIndex> files = localFiles();

        // 载入data.json
        JSONArray jsonArray = JSONUtil.parseArray(FileUtil.readString(new File(dataFilePath), StandardCharsets.UTF_8));
        List<DataIndex> dataIndexList = JSONUtil.toList(jsonArray, DataIndex.class);
        Map<String, DataIndex> dataIndexMap = dataIndexList.stream().collect(Collectors.toMap(DataIndex::getHashCode, dataIndex -> dataIndex));

        //  halo文章集
        List<HaloIndex> list = list();
//        Map<String, HaloIndex> haloIdMap = list.stream().collect(Collectors.toMap(HaloIndex::getHaloId, haloIndex -> haloIndex));
//        Map<String, HaloIndex> haloTitleMap = list.stream().collect(Collectors.toMap(HaloIndex::getHaloTitle, haloIndex -> haloIndex));


        // 遍历文件
        for (FileIndex fileIndex : files) {
            String msg = "";
            String hashCode = fileIndex.getHasCode();
            DataIndex dataIndex = new DataIndex();
            dataIndex.setHashCode(hashCode);
            dataIndex.setFilePath(fileIndex.getFilePath());
            dataIndex.setHashCode(fileIndex.getHasCode());
            dataIndex.setFileName(fileIndex.getName());
            dataIndex.setMsg(msg);
            dataIndex.setHaloTitle("");
            dataIndex.setHaloId("");

            // 如果已存在文件，则进行对比
            if (dataIndexMap.containsKey(hashCode) && (ObjectUtil.isNotEmpty(dataIndexMap.get(hashCode).getHaloId()))) {
                msg = msg + fileIndex.getName() + "文章已存在";
                System.out.println();
                String id = dataIndexMap.get(hashCode).getHaloId();
                // 获取文章内容比较是否一样
                HaloHeadContent content = content(id);
                if (ObjectUtil.isNotEmpty(content)) {
                    String raw = content.getRaw();
                    String fileContent = FileUtil.readString(new File(fileIndex.getFilePath()), StandardCharsets.UTF_8);
                    // 比较内容是否相同
                    if (fileContent.equals(raw)) {
                        msg = msg + fileIndex.getName() + ";内容一致，跳过更新";
                        System.out.println(msg);
                    } else {
                        msg = msg + fileIndex.getName() + ";内容不一致，进行更新内容";
                        System.out.println(msg);
                        // 不同则进行更新
                        update(id, fileContent);
                    }
                    // 比较标题是否相同
                    JSONObject info = info(id);
                    JSONObject spec = info.getJSONObject("spec");
                    String title = spec.getStr("title");
                    if (StrUtil.isNotBlank(title)) {
                        if (title.equals(fileIndex.getTitle())) {
                            msg = msg + "；标题相同，跳过更新标题";
                        } else {
                            msg = msg + "；标题不相同，进行更新标题";
                            updateTitle(id, fileIndex.getTitle(), info);
                        }
                    }
                    dataIndex.setMsg(msg);
                    dataIndex.setHaloId(id);
                    dataIndex.setHaloTitle(fileIndex.getTitle());
                }
            } else {
                // 如果不存在文件，则需要新增
                String id = UUID.randomUUID().toString();
                msg = fileIndex.getName() + "文章不存在，进行添加";
                System.out.println(msg);
                String content = FileUtil.readString(new File(fileIndex.getFilePath()), StandardCharsets.UTF_8);
                JSONObject saveBody = createSaveRequestTemplate(id, fileIndex.getTitle(), content, true);
                save(saveBody);
                dataIndex.setHaloId(id);
                dataIndex.setHaloTitle(fileIndex.getTitle());
                dataIndex.setMsg(msg);
            }
            result.add(dataIndex);
        }
        // 完成后写入/更新data.json
        jsonArray = JSONUtil.parseArray(result);
        String jsonFormatStr = JSONUtil.formatJsonStr(jsonArray.toString());
        FileUtil.writeString(jsonFormatStr, new File(dataFilePath), StandardCharsets.UTF_8);
        System.out.println("全部完成，消息请查看data.json");
    }

    //@Test
    public List<HaloIndex> list() {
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
     * 新增
     */
    @Test
    public void t1() {
        String id = "";
        HttpRequest request = HttpUtil.createRequest(Method.PUT, host + "/apis/api.console.halo.run/v1alpha1/posts/" + id + "/content");
        request.header("Authorization", "Bearer " + token);
        request.header("Content-Type", "application/json");
        JSONObject jsonObject = new JSONObject();
        // 类型
        jsonObject.put("rawType", "markdown");
        //
        // jsonObject.put("content", "11");
        // 内容
        String raw = FileUtil.readUtf8String(new File("/Volumes/gaopuguang/project/halo-sync/src/main/resources/demo.md"));
        jsonObject.put("raw", raw);
        request.body(JSONUtil.toJsonStr(jsonObject));
        HttpResponse response = request.execute();
        System.out.println(response.body());
    }

    /**
     * 新增
     */
    //@Test
    public void save(JSONObject jsonObject) {
        //JSONObject jsonObject = createSaveRequestTemplate("我的测试222", true);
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
    //@Test
    public HaloHeadContent content(String id) {
        //String id = "407fa362-8f07-4110-828d-1fab60244a0b";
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
    //@Test
    public JSONObject info(String id) {
        //String id = "68b64c05-c222-4589-a8e5-67137a081b2f";
        HttpRequest request = HttpUtil.createRequest(Method.GET, host + "/apis/content.halo.run/v1alpha1/posts/" + id);
        request.header("Authorization", "Bearer " + token);
        request.header("Content-Type", "application/json");
        HttpResponse response = request.execute();
        //System.out.println(jsonObject);
        return JSONUtil.parseObj(response.body());
    }

    /**
     * 更新
     */
    // @Test
    public void update(String id, String raw) {
        //String name = "0874f5a6-a00d-4199-b6ac-bc9178fb8ed8";
        HttpRequest request = HttpUtil.createRequest(Method.PUT, host + "/apis/api.console.halo.run/v1alpha1/posts/" + id + "/content");
        request.header("Authorization", "Bearer " + token);
        request.header("Content-Type", "application/json");
        JSONObject jsonObject = new JSONObject();
        // 类型
        jsonObject.put("rawType", "markdown");
        //
        // jsonObject.put("content", "11");
        // 内容
        //String raw = FileUtil.readUtf8String(new File("/Volumes/gaopuguang/project/halo-sync/src/main/resources/demo.md"));
        jsonObject.put("raw", raw);
        request.body(JSONUtil.toJsonStr(jsonObject));
        HttpResponse response = request.execute();
        System.out.println(response.body());
    }

    /**
     * 发布
     */
    //@Test
    public void publish(String id) {
        //String name = "407fa362-8f07-4110-828d-1fab60244a0b";
        HttpRequest request = HttpUtil.createRequest(Method.PUT, host + "/apis/api.console.halo.run/v1alpha1/posts/" + id + "/publish");
        request.charset(StandardCharsets.UTF_8);
        request.header("Authorization", "Bearer " + token);
        HttpResponse response = request.execute();
        System.out.println(response.body());
    }

    /**
     * 发布
     */
    //@Test
    public void publishTest(String id) {
        //String name = "59b2a91a-2cb1-4e8b-9d7f-17a8fe0c7425";
        HttpRequest request = HttpUtil.createRequest(Method.PUT, host + "/apis/api.console.halo.run/v1alpha1/posts/" + id + "/publish");
        request.charset(StandardCharsets.UTF_8);
        request.header("Authorization", "Bearer " + token);
        HttpResponse response = request.execute();
        System.out.println(response.body());
    }

    /**
     * 更新title
     */
    //@Test
    public void updateTitle(String id, String title, JSONObject body) {
//        String id = "68b64c05-c222-4589-a8e5-67137a081b2f";
//        String title = "测试222";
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
    //@Test
    public List<FileIndex> localFiles() {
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
     * 创建保存请求时的模版
     */
    //@Test
    public JSONObject createSaveRequestTemplate(String id, String title, String contentRaw, Boolean publish) {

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
