import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

public class ExecHalo {

    private static final String dataFilePath = "/Volumes/gaopuguang/project/halo-sync/src/main/resources/data.json";

    /**
     * 使用前修改haloUtils静态参数，第一次执行前修改data.json内容为[]，此后不必修改
     * 执行本地文件扫描+更新内容+更新标题+新增+发布
     * @param args args
     */
    public static void main(String[] args) {
        // 结果集
        List<DataIndex> result = new ArrayList<>();

        // 准备markdown文件集
        List<FileIndex> files = HaloUtils.localFiles();

        // 载入data.json
        JSONArray jsonArray = JSONUtil.parseArray(FileUtil.readString(new File(dataFilePath), StandardCharsets.UTF_8));
        Map<String, DataIndex> dataIndexMap = new HashMap<>();
        if (ObjectUtil.isNotEmpty(jsonArray)) {
            List<DataIndex> dataIndexList = JSONUtil.toList(jsonArray, DataIndex.class);
            dataIndexMap = dataIndexList.stream().collect(Collectors.toMap(DataIndex::getHashCode, dataIndex -> dataIndex));
        }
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
                HaloHeadContent content = HaloUtils.content(id);
                if (ObjectUtil.isNotEmpty(content)) {
                    String raw = content.getRaw();
                    String fileContent = FileUtil.readString(new File(fileIndex.getFilePath()), StandardCharsets.UTF_8);
                    // 比较内容是否相同
                    if (fileContent.equals(raw)) {
                        msg = msg + ";内容一致，跳过更新";
                        System.out.println(msg);
                    } else {
                        msg = msg + ";内容不一致，进行更新内容";
                        System.out.println(msg);
                        // 不同则进行更新
                        HaloUtils.update(id, fileContent);
                    }
                    // 比较标题是否相同
                    JSONObject info = HaloUtils.info(id);
                    JSONObject spec = info.getJSONObject("spec");
                    String title = spec.getStr("title");
                    if (StrUtil.isNotBlank(title)) {
                        if (title.equals(fileIndex.getTitle())) {
                            msg = msg + "；标题相同，跳过更新标题";
                        } else {
                            msg = msg + "；标题不相同，进行更新标题";
                            HaloUtils.updateTitle(id, fileIndex.getTitle(), info);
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
                JSONObject saveBody = HaloUtils.createSaveRequestTemplate(id, fileIndex.getTitle(), content, true);
                HaloUtils.save(saveBody);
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
}
