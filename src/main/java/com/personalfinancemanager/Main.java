package com.personalfinancemanager;

import com.personalfinancemanager.service.AuthService;
import com.personalfinancemanager.service.WalletService;
import com.personalfinancemanager.ui.ConsoleUI;

public class Main {
    public static void main(String[] args) {
        AuthService auth = new AuthService();
        WalletService walletService = new WalletService();

        ConsoleUI ui = new ConsoleUI(auth, walletService);
        ui.start();
    }
}
