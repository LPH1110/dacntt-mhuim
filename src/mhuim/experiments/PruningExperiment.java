package src.mhuim.experiments;

import src.mhuim.algo.DepthfirstMiner;
import src.mhuim.algo.LevelwiseMiner;
import src.mhuim.core.UncertainDatabase;

import java.io.File;
import java.io.PrintWriter;
import java.util.Locale;

public class PruningExperiment {

    public static void runExperiment(UncertainDatabase database, double[] minUtils, double minProb, long timeoutMs) {
        System.out.println("\n========== BẮT ĐẦU THỰC NGHIỆM 3: PRUNING POWER ==========");
        String csvFile = "./mhuim/experiments/results/pruning_results.csv";

        try (PrintWriter writer = new PrintWriter(new File(csvFile))) {
            writer.println("Algorithm,MinUtil,SearchSpaceSize,Runtime_ms,Status");

            LevelwiseMiner levelwiseMiner = new LevelwiseMiner();
            DepthfirstMiner depthfirstMiner = new DepthfirstMiner();

            for (double minUtil : minUtils) {
                System.out.println("\n>>> Testing MinUtil = " + minUtil + "...");

                // 1. Chạy Depth-first
                BenchmarkExperiment.ExperimentResult resDF = BenchmarkExperiment.run(
                        depthfirstMiner, database, minUtil, minProb, timeoutMs);
                
                long dfSpace = depthfirstMiner.getSearchSpaceSize();
                System.out.println("[Depth-first] Không gian tìm kiếm: " + dfSpace + " Utility-Lists");
                writer.printf(Locale.US, "%s,%.1f,%d,%d,%s\n", 
                        "Depthfirst", minUtil, dfSpace, resDF.runtimeMs, resDF.isSuccess ? "Success" : "Timeout");

                System.gc(); try { Thread.sleep(1000); } catch (Exception e) {}

                // 2. Chạy Level-wise
                BenchmarkExperiment.ExperimentResult resLW = BenchmarkExperiment.run(
                        levelwiseMiner, database, minUtil, minProb, timeoutMs);
                
                long lwSpace = resLW.isSuccess ? levelwiseMiner.getSearchSpaceSize() : -1;
                System.out.println("[Level-wise] Không gian tìm kiếm: " + (resLW.isSuccess ? lwSpace + " Candidates" : "TIMEOUT/OOM"));
                writer.printf(Locale.US, "%s,%.1f,%d,%d,%s\n", 
                        "Levelwise", minUtil, lwSpace, resLW.runtimeMs, resLW.isSuccess ? "Success" : "Timeout");

                System.gc(); try { Thread.sleep(1000); } catch (Exception e) {}
            }
            System.out.println("\n[OK] Đã xuất kết quả Pruning ra file: " + csvFile);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}