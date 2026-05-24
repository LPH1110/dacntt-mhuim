package src.mhuim.experiments;

import src.mhuim.algo.DepthfirstMiner;
import src.mhuim.algo.LevelwiseMiner;
import src.mhuim.core.UncertainDatabase;

import java.io.File;
import java.io.PrintWriter;
import java.util.List;
import java.util.Locale;

public class RuntimeExperiment {

    public static void runExperiment(UncertainDatabase database, double[] minUtils, double minProb, long timeoutMs) {
        System.out.println("\n========== BẮT ĐẦU THỰC NGHIỆM 1: RUNTIME BENCHMARK ==========");
        String csvFile = "./mhuim/experiments/results/benchmark_results.csv";

        try (PrintWriter writer = new PrintWriter(new File(csvFile))) {
            // Viết Header cho CSV
            writer.println("Algorithm,MinUtil,Runtime_ms,HUICount,Status");

            LevelwiseMiner levelwiseMiner = new LevelwiseMiner();
            DepthfirstMiner depthfirstMiner = new DepthfirstMiner();

            for (double minUtil : minUtils) {
                System.out.println("\n>>> Testing MinUtil = " + minUtil + "...");

                // 1. Chạy Depth-first
                BenchmarkExperiment.ExperimentResult resDF = BenchmarkExperiment.run(
                        depthfirstMiner, database, minUtil, minProb, timeoutMs);
                
                System.out.println("[Depth-first] Thời gian: " + (resDF.isSuccess ? resDF.runtimeMs + " ms" : "TIMEOUT"));
                writer.printf(Locale.US, "%s,%.1f,%d,%d,%s\n", 
                        "Depthfirst", minUtil, resDF.runtimeMs, resDF.huiCount, resDF.isSuccess ? "Success" : "Timeout");

                System.gc(); try { Thread.sleep(1000); } catch (Exception e) {}

                // 2. Chạy Level-wise
                BenchmarkExperiment.ExperimentResult resLW = BenchmarkExperiment.run(
                        levelwiseMiner, database, minUtil, minProb, timeoutMs);
                
                System.out.println("[Level-wise] Thời gian: " + (resLW.isSuccess ? resLW.runtimeMs + " ms" : "TIMEOUT"));
                writer.printf(Locale.US, "%s,%.1f,%d,%d,%s\n", 
                        "Levelwise", minUtil, resLW.runtimeMs, resLW.huiCount, resLW.isSuccess ? "Success" : "Timeout");

                System.gc(); try { Thread.sleep(1000); } catch (Exception e) {}
            }
            System.out.println("\n[OK] Đã xuất kết quả Runtime ra file: " + csvFile);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}