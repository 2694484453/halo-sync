import java.io.Serializable;

public class DataIndex implements Serializable {

    private String fileName;

    private String haloTitle;

    private String haloId;

    /**
     * 作为主键
     */
    private String hashCode;

    private String filePath;

    private String msg;


    public String getHaloTitle() {
        return haloTitle;
    }

    public void setHaloTitle(String haloTitle) {
        this.haloTitle = haloTitle;
    }

    public String getHaloId() {
        return haloId;
    }

    public void setHaloId(String haloId) {
        this.haloId = haloId;
    }

    public String getHashCode() {
        return hashCode;
    }

    public void setHashCode(String hashCode) {
        this.hashCode = hashCode;
    }

    public String getFilePath() {
        return filePath;
    }

    public void setFilePath(String filePath) {
        this.filePath = filePath;
    }

    public String getMsg() {
        return msg;
    }

    public void setMsg(String msg) {
        this.msg = msg;
    }

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }
}
