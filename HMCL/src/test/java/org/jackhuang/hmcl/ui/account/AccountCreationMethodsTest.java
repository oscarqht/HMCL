// SPDX-FileCopyrightText: Copyright (C) 2026 The HMCL Authors
// SPDX-License-Identifier: GPL-3.0-or-later WITH AdditionRef-HMCL
package org.jackhuang.hmcl.ui.account;

import org.jackhuang.hmcl.auth.AuthenticationException;
import org.jackhuang.hmcl.auth.offline.OfflineAccountFactory;
import org.jackhuang.hmcl.setting.Accounts;
import org.jetbrains.annotations.NotNullByDefault;
import org.jetbrains.annotations.Nullable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

/// Covers account creation before Microsoft sign-in, including saved method preferences.
@NotNullByDefault
final class AccountCreationMethodsTest {
    /// The region gate affects third parties but never prevents creating a local session.
    @ParameterizedTest
    @CsvSource({"auto, US, true", "auto, CN, false", "auto, , true",
            "true, US, true", "true, CN, true", "false, US, false"})
    void freshProfile(String property, @Nullable String region, boolean expectedRestriction) throws AuthenticationException {
        boolean restricted = AccountCreationMethods.restrictsThirdParty(property, region);
        var methods = AccountCreationMethods.available(restricted);
        assertEquals(expectedRestriction, restricted);
        assertEquals(!expectedRestriction, methods.contains(Accounts.FACTORY_AUTHLIB_INJECTOR));
        assertTrue(methods.contains(Accounts.FACTORY_MICROSOFT));
        assertTrue(methods.contains(Accounts.FACTORY_OFFLINE));
        assertSame(expectedRestriction ? Accounts.FACTORY_MICROSOFT : Accounts.FACTORY_OFFLINE,
                AccountCreationMethods.preferred(methods, null));
        assertSame(expectedRestriction ? Accounts.FACTORY_MICROSOFT : Accounts.FACTORY_AUTHLIB_INJECTOR,
                AccountCreationMethods.preferred(methods, "authlibInjector"));

        var offline = assertInstanceOf(OfflineAccountFactory.class, AccountCreationMethods.preferred(methods, "offline"));
        var account = offline.create(null, "LocalPlayer", null, null, null);
        var session = account.logIn();
        assertEquals("LocalPlayer", session.getUsername());
        assertEquals(account.getProfileID(), session.getUUID());
    }
}
