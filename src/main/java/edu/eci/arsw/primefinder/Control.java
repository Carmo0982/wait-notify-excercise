/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package edu.eci.arsw.primefinder;

import java.util.Scanner;

/**
 *
 */
public class Control extends Thread {
    
    private final static int NTHREADS = 3;
    private final static int MAXVALUE = 30000000;
    private final static int TMILISECONDS = 4000;

    private final int NDATA = MAXVALUE / NTHREADS;

    private PrimeFinderThread pft[];

    private final Object monitor = new Object();
    private volatile boolean debePausarse = false;

    private Control() {
        super();
        this.pft = new PrimeFinderThread[NTHREADS];

        int i;
        for(i = 0;i < NTHREADS - 1; i++) {
            PrimeFinderThread elem = new PrimeFinderThread(i*NDATA, (i+1)*NDATA, monitor, this);
            pft[i] = elem;
        }
        pft[i] = new PrimeFinderThread(i*NDATA, MAXVALUE + 1, monitor, this);
    }
    
    public static Control newControl() {
        return new Control();
    }

    @Override
    public void run() {
        for(int i = 0;i < NTHREADS;i++ ) {
            pft[i].start();
        }

        Scanner scanner = new Scanner(System.in);
        while(isThereAliveThreads()) {
            try {
                Thread.sleep(TMILISECONDS);

                synchronized(monitor) {
                    debePausarse = true;
                }

                Thread.sleep(100);
                int totalPrimos = 0;
                for(int i = 0; i < NTHREADS; i++) {
                    totalPrimos += pft[i].getPrimes().size();
                }

                System.out.println("\n========================================");
                System.out.println("Números primos encontrados hasta ahora: " + totalPrimos);
                System.out.println("Presiona ENTER para continuar...");
                System.out.println("========================================");

                scanner.nextLine();

                synchronized(monitor) {
                    debePausarse = false;
                    monitor.notifyAll();
                }

            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }

        int totalPrimos = 0;
        for(int i = 0; i < NTHREADS; i++) {
            totalPrimos += pft[i].getPrimes().size();
        }

        System.out.println("\n========================================");
        System.out.println("FINALIZADO");
        System.out.println("Total de números primos encontrados: " + totalPrimos);
        System.out.println("========================================");

        scanner.close();
    }

    public boolean getDebePausarse() {
        return debePausarse;
    }

    private boolean isThereAliveThreads() {
        for(int i = 0; i < NTHREADS; i++) {
            if(pft[i].isAlive()) {
                return true;
            }
        }
        return false;
    }




    
}
