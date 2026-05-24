package src.mhuim.algo;

import src.mhuim.core.Item;
import src.mhuim.core.Itemset;
import src.mhuim.core.Transaction;
import src.mhuim.core.UncertainDatabase;
import src.mhuim.core.PUList;
import src.mhuim.algo.AbstractMiner;

import java.util.*;

/**
 * Thuật toán khai phá tập mục hữu dụng cao không chắc chắn theo chiều sâu (Depth-first Miner).
 * Thuật toán này sử dụng cấu trúc Danh sách độ hữu dụng tiềm năng (PUList) và cơ chế duyệt cây
 * không gian tìm kiếm đệ quy kết hợp cắt tỉa thông minh bằng Remaining Expected Utility (REU).
 */
public class DepthfirstMiner extends AbstractMiner {
    private long generatedListsCount = 0;

    @Override
    public long getSearchSpaceSize() { return generatedListsCount; }

    /**
     * Thực thi khai phá tập mục hữu dụng cao không chắc chắn bằng thuật toán duyệt theo chiều sâu (Depth-first).
     * 
     * @param database Cơ sở dữ liệu đầu vào không chắc chắn
     * @param minUtil Ngưỡng độ hữu dụng tối thiểu
     * @param minProb Ngưỡng xác suất xuất hiện tối thiểu
     * @return Danh sách các tập mục hữu dụng cao không chắc chắn cực đại (Maximal HUIs)
     */
    @Override
    public List<Itemset> mine(UncertainDatabase database, double minUtil, double minProb) {
        System.out.println("========== BẮT ĐẦU DEPTH-FIRST MINER ==========");
        this.generatedListsCount = 0;
        long startTime = System.currentTimeMillis();

        List<Itemset> HUIs = new ArrayList<>();

        // 1. Tính TWUE để lọc item và Sắp xếp không gian tìm kiếm
        Map<Integer, Double> twueMap = calculateTWUE(database);
        
        List<Integer> validCandidates = new ArrayList<>();
        for (Map.Entry<Integer, Double> entry : twueMap.entrySet()) {
            if (entry.getValue() >= minUtil) {
                validCandidates.add(entry.getKey());
            }
        }

        // Bắt buộc: Sắp xếp các Item theo TWUE tăng dần (Tối ưu hóa chặn trên REU)
        validCandidates.sort((i1, i2) -> Double.compare(twueMap.get(i1), twueMap.get(i2)));

        // 2. Khởi tạo danh sách 1-itemset ban đầu
        List<PUList> initialLists = buildInitialLists(database, validCandidates, twueMap);
        this.generatedListsCount += initialLists.size();
        System.out.println("Khởi tạo xong " + initialLists.size() + " PU-Lists trong RAM.");

        // 3. Khai phá đệ quy theo chiều sâu (DFS)
        search(new ArrayList<>(), null, initialLists, minUtil, minProb, HUIs);

        // 4. Lọc Maximal HUI
        List<Itemset> maximalHUI = filterMaximal(HUIs);

        long endTime = System.currentTimeMillis();
        System.out.println("========== KẾT QUẢ DEPTH-FIRST ==========");
        System.out.println("Thời gian chạy: " + (endTime - startTime) + " ms");
        System.out.println("Tổng số Maximal HUI: " + maximalHUI.size());

        return maximalHUI;
    }

    /**
     * Tìm kiếm đệ quy theo chiều sâu để duyệt không gian tìm kiếm dạng cây (Search Space Tree).
     * 
     * @param prefixIDs Danh sách mã định danh làm tiền tố của nhánh hiện tại
     * @param P PUList của tập tiền tố
     * @param extensions Danh sách các PUList có thể mở rộng từ tiền tố hiện tại
     * @param minUtil Ngưỡng độ hữu dụng tối thiểu
     * @param minProb Ngưỡng xác suất tối thiểu
     * @param allHUI Danh sách lưu trữ tất cả các tập hữu dụng cao thực sự được tìm thấy
     */
    private void search(List<Integer> prefixIDs, PUList P, List<PUList> extensions, 
                        double minUtil, double minProb, List<Itemset> allHUI) {
        
        for (int i = 0; i < extensions.size(); i++) {
            PUList px = extensions.get(i);

            checkTimeout();
            
            // 1. Kiểm tra xem bản thân Px có phải là HUI không
            if (px.getTotalExpectedUtility() >= minUtil && px.getTotalSupport() >= minProb) {
                List<Integer> huiIDs = new ArrayList<>(prefixIDs);
                huiIDs.add(px.getItemsetID());
                
                Itemset hui = new Itemset(huiIDs);
                hui.setExpectedUtility(px.getTotalExpectedUtility());
                hui.setExpectedSupport(px.getTotalSupport());
                allHUI.add(hui);
            }
            
            // 2. Cắt tỉa (Pruning) bằng REU: Nếu Tổng EU + REU < minUtil thì bỏ nhánh này (Dừng đệ quy)
            if (px.getTotalExpectedUtility() + px.getTotalRemainingExpectedUtility() >= minUtil) {
                List<PUList> extensionsOfPx = new ArrayList<>();
                
                // Sinh các list con bằng phép giao (Intersect)
                for (int j = i + 1; j < extensions.size(); j++) {
                    checkTimeout();

                    PUList py = extensions.get(j);
                    
                    // Giao Px và Py để tạo ra Pxy
                    PUList pxy = construct(P, px, py);
                    
                    // Lại cắt tỉa sớm Pxy
                    if (pxy.getTotalExpectedUtility() + pxy.getTotalRemainingExpectedUtility() >= minUtil) {
                        extensionsOfPx.add(pxy);
                    }
                }
                
                // Đi sâu xuống nhánh tiếp theo
                List<Integer> newPrefix = new ArrayList<>(prefixIDs);
                newPrefix.add(px.getItemsetID());
                search(newPrefix, px, extensionsOfPx, minUtil, minProb, allHUI);
            }
        }
    }

    /**
     * Giao hai danh sách PUList (px và py) ứng với tập tiền tố P chung để tạo ra PUList của tập mục kết hợp pxy.
     * 
     * @param P PUList của tập tiền tố chung (có thể null nếu X và Y là các item đơn lẻ ban đầu)
     * @param px PUList của tập mục X
     * @param py PUList của tập mục Y
     * @return Đối tượng PUList đại diện cho tập kết hợp XY
     */
    private PUList construct(PUList P, PUList px, PUList py) {
        this.generatedListsCount++;
        PUList pxy = new PUList(py.getItemsetID());
        
        int i = 0, j = 0, k = 0; // 3 con trỏ
        
        // Quét 1 vòng duy nhất (O(N))
        while (i < px.getElements().size() && j < py.getElements().size()) {
            PUList.Element ex = px.getElements().get(i);
            PUList.Element ey = py.getElements().get(j);
            
            if (ex.getTid() == ey.getTid()) { // Giao dịch chung
                double u_p = 0.0;
                double p_p = 1.0;
                
                // Lấy thông tin từ Element của Tiền tố (Prefix P)
                if (P != null) {
                    while (P.getElements().get(k).getTid() < ex.getTid()) k++;
                    PUList.Element ep = P.getElements().get(k);
                    u_p = ep.getActualUtility();
                    p_p = ep.getExpectedSupport();
                }
                
                // Công thức cốt lõi 
                double u_xy = ex.getActualUtility() + ey.getActualUtility() - u_p;
                double p_xy = (ex.getExpectedSupport() * ey.getExpectedSupport()) / p_p;
                double eu_xy = u_xy * p_xy;
                double reu_xy = ey.getRemainingExpectedUtility() * (ex.getExpectedSupport() / p_p); 
                
                pxy.addElement(new PUList.Element(ex.getTid(), u_xy, p_xy, eu_xy, reu_xy));
                
                i++; j++;
            } else if (ex.getTid() < ey.getTid()) {
                i++;
            } else {
                j++;
            }
        }
        return pxy;
    }

    /**
     * Khởi dựng danh sách PUList ban đầu cho tất cả các item đơn lẻ thỏa mãn ngưỡng TWUE lọc trước.
     * 
     * @param db Cơ sở dữ liệu không chắc chắn đầu vào
     * @param validItems Danh sách các mã định danh item thỏa mãn điều kiện lọc TWUE
     * @param twueMap Bản đồ ánh xạ giá trị TWUE của các item
     * @return Danh sách các PUList tương ứng với từng item đơn lẻ
     */
    private List<PUList> buildInitialLists(UncertainDatabase db, List<Integer> validItems, Map<Integer, Double> twueMap) {
        Map<Integer, PUList> mapLists = new HashMap<>();
        for (Integer itemID : validItems) mapLists.put(itemID, new PUList(itemID));

        for (Transaction t : db.getTransactions()) {
            checkTimeout();
            // Lọc và Sắp xếp item trong Transaction theo TWUE tăng dần
            List<Item> itemsInT = new ArrayList<>();
            for (Item item : t.getItems()) {
                if (validItems.contains(item.getId())) itemsInT.add(item);
            }
            itemsInT.sort((i1, i2) -> Double.compare(twueMap.get(i1.getId()), twueMap.get(i2.getId())));
            
            // Tính REU (Tính từ phải qua trái)
            double currentREU = 0.0;
            double[] remainingEU = new double[itemsInT.size()];
            for (int i = itemsInT.size() - 1; i >= 0; i--) {
                remainingEU[i] = currentREU;
                Item item = itemsInT.get(i);
                currentREU += (item.getActualUtility() * item.getProbability());
            }
            
            // Đẩy vào PUList
            for (int i = 0; i < itemsInT.size(); i++) {
                Item item = itemsInT.get(i);
                double u = item.getActualUtility();
                double p = item.getProbability();
                double eu = u * p;
                double reu = p * remainingEU[i];
                
                mapLists.get(item.getId()).addElement(new PUList.Element(t.getTid(), u, p, eu, reu));
            }
        }
        
        List<PUList> initialLists = new ArrayList<>();
        for (Integer itemID : validItems) initialLists.add(mapLists.get(itemID));
        return initialLists;
    }
}