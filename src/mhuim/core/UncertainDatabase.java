package src.mhuim.core;

import java.util.ArrayList;
import java.util.List;

/**
 * Lớp đại diện cho Cơ sở dữ liệu không chắc chắn (Uncertain Database).
 * Lưu trữ danh sách các giao dịch (Transactions) và tính toán tổng độ hữu dụng kỳ vọng (expected utility)
 * của toàn bộ cơ sở dữ liệu.
 */
public class UncertainDatabase {
    private final List<Transaction> transactions;
    
    // Tổng Expected Utility của toàn bộ Database
    private double totalDatabaseExpectedUtility;

    /**
     * Khởi tạo một đối tượng cơ sở dữ liệu không chắc chắn mới và rỗng.
     */
    public UncertainDatabase() {
        this.transactions = new ArrayList<>();
        this.totalDatabaseExpectedUtility = 0.0;
    }

    /**
     * Thêm một giao dịch vào cơ sở dữ liệu và cộng dồn tổng độ hữu dụng kỳ vọng của nó vào tổng cơ sở dữ liệu.
     * 
     * @param transaction Giao dịch cần thêm
     */
    public void addTransaction(Transaction transaction) {
        this.transactions.add(transaction);
        this.totalDatabaseExpectedUtility += transaction.getTransactionExpectedUtility();
    }

    /**
     * Lấy danh sách toàn bộ các giao dịch trong cơ sở dữ liệu.
     * 
     * @return Danh sách các đối tượng Transaction
     */
    public List<Transaction> getTransactions() {
        return this.transactions;
    }

    /**
     * Lấy tổng độ hữu dụng kỳ vọng của toàn bộ cơ sở dữ liệu.
     * 
     * @return Giá trị tổng độ hữu dụng kỳ vọng của database dưới dạng số thực
     */
    public double getTotalDatabaseExpectedUtility() {
        return this.totalDatabaseExpectedUtility;
    }

    /**
     * Trả về tổng số lượng giao dịch hiện có trong cơ sở dữ liệu.
     * 
     * @return Số lượng giao dịch dưới dạng số nguyên
     */
    public int size() {
        return this.transactions.size();
    }
}