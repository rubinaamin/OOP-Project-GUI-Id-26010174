package campusquest;

// A quest belongs to one location. It is finished when every challenge
// at that location is solved. Then the player gets the reward points.
public class Quest {

    private String title;
    private String description;
    private String locationName;
    private int rewardPoints;

    public Quest(String title, String description, String locationName, int rewardPoints) {
        this.title = title;
        this.description = description;
        this.locationName = locationName;
        this.rewardPoints = rewardPoints;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public String getLocationName() {
        return locationName;
    }

    public int getRewardPoints() {
        return rewardPoints;
    }
}
