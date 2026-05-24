package src.mhuim.algo;

import src.mhuim.core.Item;
import src.mhuim.core.Itemset;
import src.mhuim.core.Transaction;
import src.mhuim.core.UncertainDatabase;
import src.mhuim.algo.AbstractMiner;

import java.util.List;
import java.util.ArrayList;
import java.util.Map;
import java.util.HashMap;
import java.util.Collections;
import java.util.Set;
import java.util.HashSet;

/**
 * Thuật toán khai phá tập mục hữu dụng cao không chắc chắn theo cấp độ (Levelwise Miner - dựa trên hướng tiếp cận Apriori).
 * Duyệt cơ sở dữ liệu từng tầng để sinh và đánh giá các ứng viên k-itemset dựa trên các điều kiện lọc TWUE, minUtil và minProb.
 */
public class LevelwiseMiner extends AbstractMiner {
    private long candidateCount = 0;

    @Override
    public long getSearchSpaceSize() { return candidateCount; }

    /**
     * Thực thi khai phá các tập mục hữu dụng cao không chắc chắn bằng thuật toán Levelwise.
     * 
     * @param database Cơ sở dữ liệu đầu vào không chắc chắn
     * @param minUtil Ngưỡng độ hữu dụng tối thiểu
     * @param minProb Ngưỡng xác suất xuất hiện tối thiểu
     * @return Danh sách các tập mục hữu dụng cao không chắc chắn cực đại (Maximal HUIs)
     */
    @Override
    public List<Itemset> mine(UncertainDatabase database, double minUtil, double minProb) {
        System.out.println("Bắt đầu chạy thuật toán Levelwise Miner...");
        this.candidateCount = 0;
        long startTime = System.currentTimeMillis();

        // Danh sách các high utility itemsets
        List<Itemset> HUIs = new ArrayList<>();

        // Bước 1: Tính TWUE (Transaction-Weighted Utility Expected) cho các Item đơn lẻ
        // Đây là ngưỡng chặn trên (Upper Bound) để loại bỏ sớm các Item không tiềm năng
        Map<Integer, Double> twueMap = calculateTWUE(database);
        
        // Bước 2: Tạo danh sách ứng viên 1-itemsets (L1) dựa trên TWUE >= minUtil
        List<Itemset> candidates = new ArrayList<>();
        for (Map.Entry<Integer, Double> entry : twueMap.entrySet()) {
            if (entry.getValue() >= minUtil) {
                candidates.add(new Itemset(Collections.singletonList(entry.getKey())));
            }
        }
        this.candidateCount += candidates.size();

        System.out.println("Tìm thấy " + candidates.size() + " ứng viên 1-itemsets thỏa mãn TWUE.");

        int k = 1; // Bắt đầu từ tập có độ dài k = 1
        while (!candidates.isEmpty()) {
            checkTimeout();

            int oldHuiSize = HUIs.size();
            List<Itemset> validCandidates = evaluateCandidates(database, candidates, minUtil, minProb, HUIs);
            
            int huisAtThisLevel = HUIs.size() - oldHuiSize;
            System.out.println("Level " + k + ": Có " + huisAtThisLevel + " HUI thực sự.");
            System.out.println("Level " + k + ": Có " + validCandidates.size() + " tập thỏa mãn TWUE để đi tiếp.");

            candidates = generateCandidates(validCandidates);
            k++;
        }

        // Bước 3: Hậu xử lý (Post-processing) để tìm tập Cực Đại (Maximal HUI)
        List<Itemset> maximalHUI = filterMaximal(HUIs);

        long endTime = System.currentTimeMillis();
        System.out.println("Hoàn thành! Thời gian chạy: " + (endTime - startTime) + " ms");
        System.out.println("Tổng số Maximal HUI tìm được: " + maximalHUI.size());

        return maximalHUI;
    }

    /**
     * Quét cơ sở dữ liệu để tính toán EU (Expected Utility) và ES (Expected Support) cho các ứng viên.
     * 
     * @param db Cơ sở dữ liệu đầu vào
     * @param candidates Danh sách các tập mục ứng viên cần đánh giá
     * @param minUtil Ngưỡng độ hữu dụng tối thiểu
     * @param minProb Ngưỡng xác suất tối thiểu
     * @param HUIs Danh sách lưu trữ các tập hữu dụng cao thực sự được tìm thấy
     * @return Danh sách các ứng viên thỏa mãn ngưỡng TWUE để tiếp tục sinh ở tầng tiếp theo
     */
    private List<Itemset> evaluateCandidates(UncertainDatabase db, List<Itemset> candidates, double minUtil, double minProb, List<Itemset> HUIs) {
        List<Itemset> validCandidates = new ArrayList<>();

        for (Itemset candidate : candidates) {
            checkTimeout();

            double totalEU = 0.0;
            double totalES = 0.0; 
            double candidateTWUE = 0.0;

            for (Transaction t : db.getTransactions()) {
                // Kiểm tra xem Giao dịch t có chứa ứng viên này không
                if (t.containsAll(candidate.getItemIDs())) {

                    // P(X) = Tích các xác suất của từng phần tử trong X
                    // U(X) = Tổng Utility của từng phần tử trong X
                    // EU(X, t) = P(X) * U(X)

                    candidateTWUE += t.getTransactionExpectedUtility();
                    
                    double pX = 1.0;
                    double uX = 0.0;
                    
                    for (int itemID : candidate.getItemIDs()) {
                        Item item = t.getItemByID(itemID);
                        if (item != null) {
                            pX *= item.getProbability(); 
                            uX += item.getActualUtility(); 
                        }
                    }
                    
                    totalEU += (pX * uX);
                    totalES += pX;
                }
            }

            candidate.setExpectedUtility(totalEU);
            candidate.setExpectedSupport(totalES);

            // Giữ lại để sinh ứng viên cho tầng kế tiếp
            if (candidateTWUE >= minUtil) {
                validCandidates.add(candidate);
            }

            // Nếu là HUI thì thêm vào danh sách kết quả
            if (totalEU >= minUtil && totalES >= minProb) {
                HUIs.add(candidate);
            }
        }

        return validCandidates;
    }

    /**
     * Sinh ứng viên C_{k} từ L_{k-1} bằng phép nối (Join).
     * 
     * @param lkMinus1 Danh sách các tập mục hợp lệ từ cấp k-1
     * @return Danh sách các tập mục ứng viên cho cấp k
     */
    private List<Itemset> generateCandidates(List<Itemset> lkMinus1) {
        List<Itemset> candidates = new ArrayList<>();
        if (lkMinus1.isEmpty()) {
            return candidates;
        }

        int kMinus1 = lkMinus1.get(0).getItemIDs().size();
        Set<Itemset> lkMinus1Set = new HashSet<>(lkMinus1);

        // Group by prefix of length kMinus1 - 1
        Map<List<Integer>, List<Itemset>> groups = new HashMap<>();
        for (Itemset itemset : lkMinus1) {
            List<Integer> ids = itemset.getItemIDs();
            List<Integer> prefix = ids.subList(0, kMinus1 - 1);
            groups.computeIfAbsent(new ArrayList<>(prefix), prefixKey -> new ArrayList<>()).add(itemset);
        }

        // Join itemsets within the same group
        for (List<Itemset> group : groups.values()) {
            checkTimeout();
            
            int size = group.size();
            for (int i = 0; i < size; i++) {
                for (int j = i + 1; j < size; j++) {
                    List<Integer> list1 = group.get(i).getItemIDs();
                    List<Integer> list2 = group.get(j).getItemIDs();

                    List<Integer> newItemIDs = new ArrayList<>(list1);
                    newItemIDs.add(list2.get(kMinus1 - 1));
                    Collections.sort(newItemIDs); // Ensure sorted order

                    Itemset candidate = new Itemset(newItemIDs);
                    if (!hasInfrequentSubset(candidate, lkMinus1Set)) {
                        candidates.add(candidate);
                    }
                }
            }
        }
        this.candidateCount += candidates.size();
        return candidates;
    }

    /**
     * Kiểm tra xem ứng viên k-itemset có chứa bất kỳ tập con (k-1)-itemset nào
     * KHÔNG nằm trong danh sách HUI hợp lệ của tầng trước hay không (cắt tỉa Apriori).
     * 
     * @param candidate Tập ứng viên cần kiểm tra
     * @param validLkMinus1Set Tập hợp các tập mục hợp lệ ở cấp độ k-1
     * @return true nếu phát hiện tập con không hợp lệ; ngược lại trả về false
     */
    private boolean hasInfrequentSubset(Itemset candidate, Set<Itemset> validLkMinus1Set) {
        List<Integer> items = candidate.getItemIDs();
        int k = items.size();
        
        // Bỏ qua với ứng viên 1-itemset hoặc 2-itemset (vì 2-itemset được nối từ 1-itemset chắc chắn hợp lệ)
        if (k <= 2) return false; 

        // Tạo ra các tập con độ dài k-1 bằng cách lần lượt bỏ đi 1 phần tử
        for (int i = 0; i < k; i++) {
            List<Integer> subsetItems = new ArrayList<>(items);
            subsetItems.remove(i);
            Itemset subset = new Itemset(subsetItems);
            
            // Nếu tập con này không tồn tại trong danh sách hợp lệ của tầng trước -> Ứng viên này vô hiệu!
            if (!validLkMinus1Set.contains(subset)) {
                return true; 
            }
        }
        return false;
    }
}