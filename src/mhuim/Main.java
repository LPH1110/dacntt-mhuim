import src.mhuim.algo.LevelwiseMiner;
import src.mhuim.algo.DepthfirstMiner;
import src.mhuim.core.Item;
import src.mhuim.core.Itemset;
import src.mhuim.core.Transaction;
import src.mhuim.core.UncertainDatabase;
import src.mhuim.algo.AbstractMiner;
import src.mhuim.experiments.*;

import java.io.*;
import java.util.*;


public class Main {
    private static final Random random = new Random(123);

    public static void main(String[] args) {
        String inputFilePath = args.length > 0 ? args[0] : "data/sample_retail.txt";
        String outputFilePath = inputFilePath.replace(".txt", "_uncertain.txt");

        System.out.println(">>> Đang chuẩn bị dữ liệu...");
        List<Transaction> transactions = readFromRawFile(inputFilePath);
        writeUncertainToFile(transactions, outputFilePath);
        UncertainDatabase retailDatabase = loadUncertainDatabase(outputFilePath);

        // --- CẤU HÌNH THỰC NGHIỆM CHUNG ---
        List<Double> minUtilsList = new ArrayList<>();
        for (double minUtil = 100000.0; minUtil >= 40000; minUtil -= 10000.0) {
            minUtilsList.add(minUtil);
        }
        double[] minUtils = minUtilsList.stream().mapToDouble(Double::doubleValue).toArray();
        double minProb = 0.5;
        long timeoutMs = 600000; // Timeout 60s

        System.out.println("\n==================================================");
        System.out.println("             HỆ THỐNG THỰC NGHIỆM MHUIM     ");
        System.out.println("==================================================");
        
        // ==========================================
        // THỰC NGHIỆM 1: ĐÁNH GIÁ THỜI GIAN CHẠY
        // ==========================================
        // RuntimeExperiment.runExperiment(retailDatabase, minUtils, minProb, timeoutMs);

        // ==========================================
        // THỰC NGHIỆM 2: ĐÁNH GIÁ SỨC MẠNH CẮT TỈA (PRUNING)
        // ==========================================
        // PruningExperiment.runExperiment(retailDatabase, minUtils, minProb, timeoutMs);

        // ==========================================
        // THỰC NGHIỆM 3: SO SÁNH DỮ LIỆU THƯA VS ĐẶC
        // ==========================================
        
        String chessInput = "data/chess.txt";
        String chessOutput = "data/chess_uncertain.txt";
        writeUncertainToFile(readFromRawFile(chessInput), chessOutput);
        UncertainDatabase chessDatabase = loadUncertainDatabase(chessOutput);
        
        double[] densityPercentages = {3.0, 2.5,2.0, 1.5, 1.0}; // Đơn vị là %
        DensityExperiment.runExperiment(retailDatabase, "Retail_Sparse", chessDatabase, "Chess_Dense", densityPercentages, minProb, timeoutMs);

        System.out.println("\n========== TẤT CẢ THỰC NGHIỆM ĐÃ HOÀN TẤT ==========");
    }

    private static List<Transaction> readFromRawFile(String inputFilePath) {
        List<Transaction> transactions = new ArrayList<>();
        
        try (BufferedReader br = new BufferedReader(new FileReader(inputFilePath))) {
            String line;
            int tid = 1;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue; // Bỏ qua dòng trống nếu có
                
                String[] itemIdsRaw = line.trim().split(" ");
                
                // Tạo một Transaction mới đại diện cho dòng hiện tại
                Transaction transaction = new Transaction(tid++);
                
                for (String itemIdStr : itemIdsRaw) {
                    int itemID = Integer.parseInt(itemIdStr);
                    Item item = createItem(itemID);
                    transaction.addItem(item);
                }
                
                // Lưu giao dịch hoàn chỉnh vào danh sách cơ sở dữ liệu
                transactions.add(transaction);
            }
            
            System.out.println("Đã chuyển đổi thành công " + transactions.size() + " giao dịch sang dạng Uncertain Database.");
            
        } catch (IOException e) {
            System.err.println("Lỗi trong quá trình đọc file: " + e.getMessage());
            e.printStackTrace();
        }

        return transactions;
    }

    private static void writeUncertainToFile(List<Transaction> transactions, String outputFilePath) {
        System.out.println("Đang tiến hành ghi dữ liệu ra file: " + outputFilePath + " ...");
        
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(outputFilePath))) {
            for (Transaction t : transactions) {
                StringBuilder lineBuilder = new StringBuilder();
                List<Item> items = t.getItems();
                
                for (int i = 0; i < items.size(); i++) {
                    Item item = items.get(i);
                    
                    // Định dạng chuỗi: ItemID:InternalUtility:Probability
                    // Sử dụng Locale.US để ép định dạng dấu phẩy động của xác suất luôn là dấu chấm (.) thay vì dấu phẩy (,)
                    String itemStr = String.format(Locale.US, "%d:%d:%.2f", 
                            item.getId(), 
                            (int) item.getActualUtility(), 
                            item.getProbability());
                    
                    lineBuilder.append(itemStr);
                    
                    // Nếu chưa phải mục cuối cùng của giao dịch thì thêm dấu cách để phân tách
                    if (i < items.size() - 1) {
                        lineBuilder.append(" ");
                    }
                }
                
                // Ghi chuỗi giao dịch hoàn chỉnh vào file và xuống dòng
                bw.write(lineBuilder.toString());
                bw.newLine();
            }
            System.out.println("Ghi file thành công!");
        } catch (IOException e) {
            System.err.println("Lỗi trong quá trình ghi file: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Sinh ngẫu nhiên số lượng (internal utility) và xác suất cho một item ID cụ thể.
     */
    private static Item createItem(int itemID) {
        int internalUtility = random.nextInt(5) + 1; // Quantity: 1 - 5
        int externalUtility = random.nextInt(5) + 1; // Profit: 1 - 5
        double probability = 0.1 + (random.nextDouble() * 0.9); // Xác suất (Probability): 0.1 - 1.0
        
        return new Item(itemID, internalUtility * externalUtility, probability);
    }

    private static UncertainDatabase loadUncertainDatabase(String inputFilePath) {
        UncertainDatabase db = new UncertainDatabase();
        
        try (BufferedReader br = new BufferedReader(new FileReader(inputFilePath))) {
            String line;
            int tid = 1;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                
                String[] itemIdsRaw = line.trim().split(" ");
                Transaction transaction = new Transaction(tid++);
                
                for (String itemStr : itemIdsRaw) {
                    // Dữ liệu có dạng: 1:1:0.99 (ID:Qty:Prob)
                    String[] parts = itemStr.split(":");
                    if (parts.length != 3) continue; // Bỏ qua nếu dòng bị lỗi format

                    int itemID = Integer.parseInt(parts[0]);
                    int utility = Integer.parseInt(parts[1]);
                    double probability = Double.parseDouble(parts[2]);
                    
                    // Tạo Item với utility đã gộp và ném vào transaction
                    Item item = new Item(itemID, utility, probability);
                    transaction.addItem(item);
                }
                db.addTransaction(transaction);
            }
        } catch (IOException e) {
            System.err.println("Lỗi đọc file: " + e.getMessage());
        }
        return db;
    }
}