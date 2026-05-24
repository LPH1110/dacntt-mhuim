package src.mhuim.experiments;

import src.mhuim.algo.DepthfirstMiner;
import src.mhuim.algo.LevelwiseMiner;
import src.mhuim.core.UncertainDatabase;
import src.mhuim.experiments.BenchmarkExperiment;

import java.io.File;
import java.io.PrintWriter;
import java.util.Locale;

public class DensityExperiment {

    public static void runExperiment(
        UncertainDatabase sparseDb, String sparseName,       
        UncertainDatabase denseDb, String denseName, 
        double[] percentages, 
        double minProb, 
        long timeoutMs
    ) {
        
        System.out.println("\n========== BẮT ĐẦU THỰC NGHIỆM 4: TÍNH THƯA/ĐẶC (DENSITY TREND) ==========");
        String csvFile = "./mhuim/experiments/results/density_results.csv";

        try (PrintWriter writer = new PrintWriter(new File(csvFile))) {
            writer.println("Dataset,Algorithm,Percentage,Runtime_ms,Status");

            LevelwiseMiner levelwiseMiner = new LevelwiseMiner();

            DepthfirstMiner depthfirstMiner = new DepthfirstMiner();

            System.out.println("--- Đang chạy trên Dataset THƯA: " + sparseName + " ---");
            for (double pct : percentages) {
                double minUtil = sparseDb.getTotalDatabaseExpectedUtility() * (pct / 100.0);
                System.out.printf("Mức %.2f%% (minUtil: %.1f)...\n", pct, minUtil);

                BenchmarkExperiment.ExperimentResult resDF = BenchmarkExperiment.run(
                        depthfirstMiner, sparseDb, minUtil, minProb, timeoutMs);
                writer.printf(Locale.US, "%s,%s,%.2f,%d,%s\n", sparseName, "Depthfirst", pct, resDF.runtimeMs, resDF.isSuccess ? "Success" : "Timeout");
                System.gc(); try { Thread.sleep(500); } catch (Exception e) {}

                BenchmarkExperiment.ExperimentResult resLW = BenchmarkExperiment.run(
                        levelwiseMiner, sparseDb, minUtil, minProb, timeoutMs);
                writer.printf(Locale.US, "%s,%s,%.2f,%d,%s\n", sparseName, "Levelwise", pct, resLW.runtimeMs, resLW.isSuccess ? "Success" : "Timeout");
                System.gc(); try { Thread.sleep(500); } catch (Exception e) {}
            }

            System.out.println("\n--- Đang chạy trên Dataset ĐẶC: " + denseName + " ---");
            for (double pct : percentages) {
                double minUtil = denseDb.getTotalDatabaseExpectedUtility() * (pct / 100.0);
                System.out.printf("Mức %.2f%% (minUtil: %.1f)...\n", pct, minUtil);

                BenchmarkExperiment.ExperimentResult resDF = BenchmarkExperiment.run(
                        depthfirstMiner, denseDb, minUtil, minProb, timeoutMs);
                writer.printf(Locale.US, "%s,%s,%.2f,%d,%s\n", denseName, "Depthfirst", pct, resDF.runtimeMs, resDF.isSuccess ? "Success" : "Timeout");
                System.gc(); try { Thread.sleep(500); } catch (Exception e) {}

                BenchmarkExperiment.ExperimentResult resLW = BenchmarkExperiment.run(
                        levelwiseMiner, denseDb, minUtil, minProb, timeoutMs);
                writer.printf(Locale.US, "%s,%s,%.2f,%d,%s\n", denseName, "Levelwise", pct, resLW.runtimeMs, resLW.isSuccess ? "Success" : "Timeout");
                System.gc(); try { Thread.sleep(500); } catch (Exception e) {}
            }

            System.out.println("\n[OK] Đã xuất kết quả Density Trend ra file: " + csvFile);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}