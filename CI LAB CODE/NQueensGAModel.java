import java.util.*;

public class NQueensGAModel {
    int noOfChromosomes; // no of solutions
    int N; // size of board or length of each chromosome
    static double CROSSOVER_PROB = 0.8;
    int[][] chromosomes;

    public int[][] initializePopulation(int noOfChromosomes, int N) {
        System.out.println("Initlial set of chromosomes: ");
        this.noOfChromosomes = noOfChromosomes;
        chromosomes = new int[noOfChromosomes][N]; // chromosomes[chromosome][NQueen]
        for (int i = 0; i < noOfChromosomes; i++) {
            // 1 to N permutation generated randomly
            chromosomes[i] = generatePermutation(N);
        }
        printChromosomes(chromosomes);
        return chromosomes;
    }

    public static void printChromosomes(int[][] chromosomes) {
        for (int[] x : chromosomes) {
            for (int y : x)
                System.out.print(y + " ");
            System.out.println(" " + fitnessValue(x));
        }
    }

    public static int[] generatePermutation(int N) {
        int[] res = new int[N];
        for (int i = 0; i < N; i++)
            res[i] = i + 1;
        for (int i = 0; i < 100; i++) {
            int i1 = (int) (Math.random() * 8);
            int i2 = (int) (Math.random() * 8);
            int temp = res[i1];
            res[i1] = res[i2];
            res[i2] = temp;
        }
        // for(int i=0;i<N;i++) System.out.print(res[i]+" ");
        // System.out.println();
        return res;
    }

    public static int fitnessValue(int[] chromosome) {
        int noOfNonAttackingPairs = 0;
        for (int i = 0; i < chromosome.length; i++) {
            for (int j = i + 1; j < chromosome.length; j++) {
                int rowDiff = (int) Math.abs(i - j);
                int colDiff = (int) Math.abs(chromosome[i] - chromosome[j]);
                if (rowDiff != colDiff)
                    noOfNonAttackingPairs++;
            }
        }
        return noOfNonAttackingPairs;
    }

    public static int[][] rouletteWheelSelection(int[][] chromosomes, int[] fitness) {
        double[] prob = new double[chromosomes.length];
        int sum = 0;
        for (int x : fitness)
            sum += x;
        for (int i = 0; i < prob.length; i++) {
            prob[i] = fitness[i] / (double) sum;
        }
        double cumSum = 0;
        for (int i = 0; i < prob.length; i++) {
            cumSum += prob[i];
            prob[i] = cumSum;
        } // cumulative probabilty

        /*
         * range 0 = 0 to p[0]
         * range i = p [i-1] to p [i]
         * range n-1 = p[n-2] to 1
         */

        int[] selectedChromosomeList = new int[chromosomes.length]; // indexes of fitness based selected chromosomes
        for (int i = 0; i < chromosomes.length; i++) {
            double rand = Math.random();
            for (int j = 0; j < prob.length; j++) { // range in which it lies
                double open, close;
                if (j == 0)
                    open = 0;
                else
                    open = prob[j - 1];
                close = prob[j];
                if (rand >= open && rand < close) {
                    // chromosome selected based on fitness
                    selectedChromosomeList[i] = j;
                    break;
                }

            }
        }
        // applying crossover probability
        Set<Integer> st = new HashSet<>();
        for (int i = 0; i < selectedChromosomeList.length; i++) {
            double rand = Math.random();
            if (rand < CROSSOVER_PROB)
                st.add(selectedChromosomeList[i]);
        }
        int i = 0;
        int[][] finalChromosomes = new int[st.size()][chromosomes[0].length];
        for (int index : st) {
            finalChromosomes[i++] = chromosomes[index];
        }
        System.out.println("Chromosomes Selected based on fitness and cross over probability: ");
        printChromosomes(finalChromosomes);
        return finalChromosomes;

    }

    public static int[][] generateOffSprings(int[][] parentChromosome) {
        // //one point crossover
        // if(parentChromosome.length<2){ //comverged
        // System.out.println("Converged!");
        // for(int i=0;i<parentChromosome.length;i++){
        // for(int j=0;j<parentChromosome[0].length;j++){
        // System.out.print(parentChromosome[i][j]+" ");
        // }
        // System.out.println();
        // }
        // return null;
        // }
        int noOfOffsprings = parentChromosome.length % 2 == 0 ? parentChromosome.length : parentChromosome.length - 1;
        int[][] offsprings = new int[noOfOffsprings][parentChromosome[0].length];
        for (int i = 0; i < noOfOffsprings; i = i + 2) {
            int[] p1 = parentChromosome[i];
            int[] p2 = parentChromosome[i + 1];
            int gene = (int) (Math.random() * (parentChromosome[0].length - 1)); // cross over into : [0,gene]
                                                                                 // [gene+1,end]
            for (int j = 0; j < p1.length; j++) {
                if (j <= gene) {
                    offsprings[i][j] = p2[j];
                    offsprings[i + 1][j] = p1[j];
                } else {
                    offsprings[i][j] = p1[j];
                    offsprings[i + 1][j] = p2[j];
                }
            }

        }
        // System.out.println("before Offsprings corrected");
        // printChromosomes(offsprings);
        // replace duplicates with missing value in each offspring
        for (int i = 0; i < noOfOffsprings; i++) {
            int[] offspring = offsprings[i];
            int cntMissing = 0;
            Set<Integer> st = new HashSet<>();
            for (int x : offspring) {
                if (st.contains(x)) {
                    cntMissing++;
                } else
                    st.add(x);
            }
            int[] missing = new int[cntMissing];
            int k = 0;
            for (int j = 1; j <= offspring.length; j++) {
                if (!st.contains(j))
                    missing[k++] = j;
            }
            st.clear();
            k = 0;
            for (int j = 0; j < offspring.length; j++) {
                if (st.contains(offspring[j])) {
                    offspring[j] = missing[k++];
                } else
                    st.add(offspring[j]);

            }
        }
        System.out.println("Generated Offsprings after CrossOver (No Mutation)");
        printChromosomes(offsprings);
        return offsprings;
    }

    public static void applyMutation(int[][] solutions) {
        double mutationProb = 1 / (solutions[0].length * 2);
        for (int i = 0; i < solutions.length; i++) {
            for (int j = 0; j < solutions[0].length; j = j + 2) {
                double rand = Math.random();
                if (rand < mutationProb) {
                    int temp = solutions[i][j];
                    solutions[i][j] = solutions[i][j + 1];
                    solutions[i][j] = temp;
                }
            }
        }
        System.out.println("Chromosomes after mutation:");
        printChromosomes(solutions);
    }

    public void generate() {
        Scanner sc = new Scanner(System.in);
        System.out.println("Enter size of board: (N): ");
        int N = sc.nextInt();
        System.out.println("Enter initlial population size: ");
        int popSize = sc.nextInt();
        this.chromosomes = initializePopulation(popSize, N);
        int cntGeneration = 0;
        while (true) {
            // get fitness array
            ++cntGeneration;
            System.out.println("--------------------------Generation Number:" + cntGeneration
                    + "---------------------------------");
            int[] fitness = new int[chromosomes.length];
            double avgFitness = 0;
            for (int i = 0; i < fitness.length; i++) {
                fitness[i] = fitnessValue(chromosomes[i]);
                avgFitness += fitness[i];
            }
            System.out.println("Average Fitness Value for Current Generation: " + avgFitness / fitness.length);
            chromosomes = rouletteWheelSelection(chromosomes, fitness);
            if (chromosomes.length <= 1) {
                System.out.println("Convergence Point");
                break;
            }
            chromosomes = generateOffSprings(chromosomes);
            applyMutation(chromosomes);
        }
        sc.close();
    }

    public static void main(String[] args) {
        NQueensGAModel model = new NQueensGAModel();
        // model.initializePopulation(8, 8); //even value for no of chromosome
        // System.out.println("NAP = "+fitnessValue(new int[]{1,3,5,4,2,6,7,8}));
        // int [][] fitChromosome = rouletteWheelSelection(new int[][]{{
        // 1,3,5,4,2,6,7,8
        // },{
        // 2,5,1,6,4,8,7,3
        // }}, new int[]{17,21});
        // for(int i=0;i<fitChromosome.length;i++){
        // for(int j=0;j<fitChromosome[0].length;j++){
        // System.out.print(fitChromosome[i][j]+" ");
        // }
        // System.out.println();
        // }
        model.generate();
    }
}
