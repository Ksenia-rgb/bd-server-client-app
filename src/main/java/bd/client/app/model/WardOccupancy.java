package bd.client.app.model;

public record WardOccupancy(String name, int occupied, int maxCount) {
    public int freePlaces() {
        return Math.max(0, maxCount - occupied);
    }

    public double fillRatio() {
        return maxCount == 0 ? 0 : (double)occupied / maxCount;
    }
}
