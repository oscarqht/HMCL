// SPDX-FileCopyrightText: Copyright (C) 2026 The HMCL Authors
// SPDX-License-Identifier: GPL-3.0-or-later WITH AdditionRef-HMCL
package org.jackhuang.hmcl.ui.account;

import org.jackhuang.hmcl.auth.AccountFactory;
import org.jackhuang.hmcl.setting.Accounts;
import org.jetbrains.annotations.NotNullByDefault;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.Unmodifiable;

import java.util.List;

/// Determines which login methods a user can choose in the generic account dialog.
@NotNullByDefault
final class AccountCreationMethods {
    /// Not instantiable.
    private AccountCreationMethods() {
    }

    /// Evaluates the region and property gate before the user's first Microsoft sign-in.
    static boolean restrictsThirdParty(String property, @Nullable String region) {
        return !("false".equals(property) || "auto".equals(property) && "CN".equals(region));
    }

    /// Local and Microsoft accounts remain available regardless of third-party restrictions.
    static @Unmodifiable List<AccountFactory<?>> available(boolean restricted) {
        return restricted ? List.of(Accounts.FACTORY_MICROSOFT, Accounts.FACTORY_OFFLINE) : Accounts.FACTORIES;
    }

    /// Selects an available saved preference, retaining the previous default for each policy.
    static AccountFactory<?> preferred(List<AccountFactory<?>> methods, @Nullable String preferred) {
        for (var method : methods) {
            if (Accounts.getLoginType(method).equals(preferred))
                return method;
        }
        return methods.get(0);
    }
}
