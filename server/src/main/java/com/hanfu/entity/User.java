package com.hanfu.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.hanfu.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@Data
@EqualsAndHashCode(callSuper = true)
public class User extends BaseEntity {
    
    private String username;
    
    @ToString.Exclude
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String password;
    
    private String nickname;
    
    private String email;
    
    private String phone;
    
    private String avatar;
    
    private String role;
} 
