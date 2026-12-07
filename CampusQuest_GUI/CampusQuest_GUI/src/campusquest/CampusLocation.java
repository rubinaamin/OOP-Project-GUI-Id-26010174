package campusquest;

public class CampusLocation {

    private String name;
    private String description;
    private int requiredPoints;

    public CampusLocation(String name, String description, int requiredPoints) {
        this.name = name;
        this.description = description;
        this.requiredPoints = requiredPoints;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public int getRequiredPoints() {
        return requiredPoints;
    }
}
