package src.mhuim.core;

import java.util.ArrayList;
import java.util.List;

/**
 * Lớp đại diện cho một giao dịch (Transaction) trong cơ sở dữ liệu không chắc chắn.
 * Mỗi giao dịch bao gồm mã giao dịch (tid), danh sách các Item không chắc chắn chứa trong đó,
 * và các thông số tổng hợp về độ hữu dụng kỳ vọng (expected utility) cũng như xác suất lũy kế của các item.
 */
public class Transaction {
    private final int tid;
    private final List<Item> items;
    private double transactionExpectedUtility; 
    private double transactionProbability; 

    /**
     * Khởi tạo một giao dịch mới với mã giao dịch được chỉ định.
     * 
     * @param tid Mã định danh của giao dịch (Transaction ID)
     */
    public Transaction(int tid) {
        this.tid = tid;
        this.items = new ArrayList<Item>();
        this.transactionExpectedUtility = 0.0;
        this.transactionProbability = 0.0;
    }
    
    /**
     * Thêm một mục (Item) vào giao dịch và tự động cập nhật các thông số kỳ vọng tương ứng.
     * 
     * @param item Đối tượng Item không chắc chắn cần thêm vào giao dịch
     */
    public void addItem(Item item) {
        this.items.add(item);
        
        // Tính Độ hữu dụng kỳ vọng (Expected Utility) của item: eu = U * P
        double itemExpectedUtility = item.getActualUtility() * item.getProbability();
        this.transactionExpectedUtility += itemExpectedUtility;
        
        // Tích lũy độ hỗ trợ kỳ vọng
        this.transactionProbability += item.getProbability();
    }

    /**
     * Lấy mã giao dịch (Transaction ID).
     * 
     * @return Mã giao dịch dưới dạng số nguyên
     */
    public int getTid() { return this.tid; }

    /**
     * Lấy danh sách toàn bộ các item có trong giao dịch này.
     * 
     * @return Danh sách chứa các đối tượng Item
     */
    public List<Item> getItems() { return this.items; }   

    /**
     * Lấy tổng độ hữu dụng kỳ vọng của toàn bộ giao dịch (Transaction Expected Utility - TEU).
     * Giá trị này thường dùng để tính toán giới hạn trên độ hữu dụng trọng số giao dịch (TWUE).
     * 
     * @return Tổng độ hữu dụng kỳ vọng của giao dịch dưới dạng số thực
     */
    public double getTransactionExpectedUtility() { return this.transactionExpectedUtility;}

    /**
     * Lấy tổng độ hỗ trợ kỳ vọng (hoặc xác suất tổng hợp) của giao dịch.
     * 
     * @return Giá trị tổng độ hỗ trợ kỳ vọng dưới dạng số thực
     */
    public double getTransactionProbability() { return this.transactionProbability;}

    /**
     * Kiểm tra xem giao dịch hiện tại có chứa tất cả các item trong danh sách mã định danh cho trước hay không.
     * 
     * @param itemIDs Danh sách mã định danh của các item cần kiểm tra
     * @return true nếu giao dịch chứa đầy đủ tất cả các item trong danh sách, ngược lại trả về false
     */
    public boolean containsAll(List<Integer> itemIDs) {
        int count = 0;
        for (Item item : this.getItems()) {
            if (itemIDs.contains(item.getId())) {
                count++;
            }
        }
        return count == itemIDs.size();
    }

    /**
     * Lấy đối tượng Item có trong giao dịch bằng mã định danh của nó.
     * 
     * @param itemID Mã định danh của item cần tìm
     * @return Đối tượng Item tương ứng nếu tìm thấy; ngược lại trả về null
     */
    public Item getItemByID(int itemID) {
        for (Item item : this.getItems()) {
            if (item.getId() == itemID) {
                return item;
            }
        }
        return null;
    }
}