package src.mhuim.core;

/**
 * Lớp đại diện cho một mục (Item) trong cơ sở dữ liệu không chắc chắn (Uncertain Database).
 * Mỗi Item chứa thông tin về mã định danh, độ hữu dụng thực tế (actual utility) và xác suất xuất hiện.
 */
public class Item {
    private final int id;
    private final double actualUtility;    // Kết quả của Internal * External tính từ lúc load file
    private final double probability;

    /**
     * Khởi tạo một đối tượng Item mới.
     * 
     * @param id Mã định danh của item
     * @param actualUtility Độ hữu dụng thực tế (tích của internal utility và external utility)
     * @param probability Xác suất xuất hiện của item trong giao dịch (giá trị từ 0.0 đến 1.0)
     */
    public Item(int id, double actualUtility, double probability) {
        this.id = id;
        this.actualUtility = actualUtility;
        this.probability = probability;
    }

    /**
     * Lấy mã định danh của item.
     * 
     * @return Mã định danh dưới dạng số nguyên
     */
    public int getId() { return id; }

    /**
     * Lấy độ hữu dụng thực tế (actual utility) của item.
     * 
     * @return Giá trị độ hữu dụng thực tế
     */
    public double getActualUtility() { return actualUtility; }

    /**
     * Lấy xác suất xuất hiện của item.
     * 
     * @return Xác suất xuất hiện dưới dạng số thực
     */
    public double getProbability() { return probability; }
}