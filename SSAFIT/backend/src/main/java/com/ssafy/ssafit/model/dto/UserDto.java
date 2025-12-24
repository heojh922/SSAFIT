package com.ssafy.ssafit.model.dto;

public class UserDto {
    private Long id;
    private String username;
    private String password;
    private String email;
    private String nickname;
    private String phone;
    private String profileImage;
    private String interests;
    private String favoriteExercise;
    private String location;
    private Integer age;
    private String gender;
    private Integer height; // cm
    private Double weight; // kg
    private String role;
    
    public UserDto() {}
    
    public UserDto(Long id, String username, String password, String email, String nickname, String phone, String profileImage, String interests, String favoriteExercise, String location, Integer age, String gender, Integer height, Double weight, String role) {
        this.id = id;
        this.username = username;
        this.password = password;
        this.email = email;
        this.nickname = nickname;
        this.phone = phone;
        this.profileImage = profileImage;
        this.interests = interests;
        this.favoriteExercise = favoriteExercise;
        this.location = location;
        this.age = age;
        this.gender = gender;
        this.height = height;
        this.weight = weight;
        this.role = role;
    }
    
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    
    public String getNickname() { return nickname; }
    public void setNickname(String nickname) { this.nickname = nickname; }
    
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    
    public String getProfileImage() { return profileImage; }
    public void setProfileImage(String profileImage) { this.profileImage = profileImage; }
    
    public String getInterests() { return interests; }
    public void setInterests(String interests) { this.interests = interests; }
    
    public String getFavoriteExercise() { return favoriteExercise; }
    public void setFavoriteExercise(String favoriteExercise) { this.favoriteExercise = favoriteExercise; }
    
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    
    public Integer getAge() { return age; }
    public void setAge(Integer age) { this.age = age; }
    
    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }
    
    public Integer getHeight() { return height; }
    public void setHeight(Integer height) { this.height = height; }
    
    public Double getWeight() { return weight; }
    public void setWeight(Double weight) { this.weight = weight; }
    
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
}
