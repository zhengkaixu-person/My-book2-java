package com.zkxproject.my_book2.entity;


public class AuthSessions {

  private String id;
  private long userId;
  private String tokenHash;
  private java.sql.Timestamp expiresAt;
  private java.sql.Timestamp revokedAt;
  private java.sql.Timestamp createdAt;


  public String getId() {
    return id;
  }

  public void setId(String id) {
    this.id = id;
  }


  public long getUserId() {
    return userId;
  }

  public void setUserId(long userId) {
    this.userId = userId;
  }


  public String getTokenHash() {
    return tokenHash;
  }

  public void setTokenHash(String tokenHash) {
    this.tokenHash = tokenHash;
  }


  public java.sql.Timestamp getExpiresAt() {
    return expiresAt;
  }

  public void setExpiresAt(java.sql.Timestamp expiresAt) {
    this.expiresAt = expiresAt;
  }


  public java.sql.Timestamp getRevokedAt() {
    return revokedAt;
  }

  public void setRevokedAt(java.sql.Timestamp revokedAt) {
    this.revokedAt = revokedAt;
  }


  public java.sql.Timestamp getCreatedAt() {
    return createdAt;
  }

  public void setCreatedAt(java.sql.Timestamp createdAt) {
    this.createdAt = createdAt;
  }

}
