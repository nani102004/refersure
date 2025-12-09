package com.webapp.refermart.tableMetadata;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class RefreshTokenMetadata {

    public static final String tableName = "RefreshToken";
    public static final String refreshTokenDynamoDBTableQualifier = "RefreshTokenDynamoDBTable";
    public static final String userIdIndexName = "userId-index";

}
