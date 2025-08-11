package models.plants;

public class Plant {
    private double weight;

    public Plant(double weight) {
        this.weight = weight;
    }

    public void grow() {
        weight += weight * 0.1;
    }

    public double getWeight() {
        return weight;
    }

    public void setWeight(double weight) {
        if (weight < 0) {
            throw new IllegalArgumentException("Weight cannot be negative");
        }
        this.weight = weight;
    }
}