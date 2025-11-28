### 项目名称：halo-sync
简介：适用于本地markdown文章简单同步到halo的工具，目前只有导入，自动更新内容，自动更新标题等功能

### 参数说明
配置HaloUtils静态参数：
> host：halo主机地址  <br/>
> token： halo的个人令牌  <br/>
> markdownPath：本地markdown的文件夹  <br/>
> ignoreFiles: 忽略的文件名称   <br/>
> saveTemplatePath：新增时模版填充文件  <br/>
> editor：安装的编辑器插件名称

数据文件： 
> dataFilePath：data.json路径，用来映射本地文件与halo文章Id的关系

### 运行
修改为自己的参数后执行ExecHalo-main方法

### release日志
>v0.0.1 文件同步的基本功能的实现

### 问题
>1. 项目原因或官方原因可能有小bug
>2. 目前需要手动发布才能看到内容（实际上文章已经有内容）猜测可能是编辑器插件或其他原因导致。。
>3. 暂无尝试其他编辑器

### bug修复
> 

### 执行后效果图

![Alt text](https://dev-gpg.oss-cn-hangzhou.aliyuncs.com/image/halo/result.png)