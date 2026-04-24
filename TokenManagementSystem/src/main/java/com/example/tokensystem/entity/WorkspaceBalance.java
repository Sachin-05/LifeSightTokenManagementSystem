package com.example.tokensystem.entity;

import jakarta.persistence.*;

@Entity
public class WorkspaceBalance {

    @Id
    private String workspaceId;

    private long availableBalance;
    private long reservedBalance;

    @Version
    private Long version;

    // getters/setters
    public String getWorkspaceId() { return workspaceId; }
    public void setWorkspaceId(String workspaceId) { this.workspaceId = workspaceId; }

    public long getAvailableBalance() { return availableBalance; }
    public void setAvailableBalance(long availableBalance) { this.availableBalance = availableBalance; }

    public long getReservedBalance() { return reservedBalance; }
    public void setReservedBalance(long reservedBalance) { this.reservedBalance = reservedBalance; }

    public Long getVersion() { return version; }
    public void setVersion(Long version) { this.version = version; }
}