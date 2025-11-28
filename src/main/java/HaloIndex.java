import java.io.Serializable;

public class HaloIndex implements Serializable {

    private String haloId;

    private String haloTitle;

    public String getHaloId() {
        return haloId;
    }

    public void setHaloId(String haloId) {
        this.haloId = haloId;
    }

    public String getHaloTitle() {
        return haloTitle;
    }

    public void setHaloTitle(String haloTitle) {
        this.haloTitle = haloTitle;
    }
}
