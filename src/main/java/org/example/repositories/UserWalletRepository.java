package org.example.repositories;

import org.example.models.UserWallet;

import java.util.Collection;
import java.util.UUID;

public interface UserWalletRepository {
    UserWallet getUserWalletByUUID(UUID id);

    Collection<UserWallet> getAllUserWallets();

    void add(UserWallet wallet);
}
