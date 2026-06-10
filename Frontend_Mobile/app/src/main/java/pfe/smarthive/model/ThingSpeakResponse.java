package pfe.smarthive.model;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class ThingSpeakResponse {
    @SerializedName("feeds")
    private List<Feed> feeds;

    public List<Feed> getFeeds() {
        return feeds;
    }
}
