package com.group3.fesnews.model;

public class FilterCriteria {
    
    private final String keyword;
    private final CategoryEnum category;
    private final String province;
    private final long startDate;
    private final long endDate;

    // Constructor chỉ được gọi thông qua Builder
    private FilterCriteria(Builder builder) {

        this.keyword = builder.keyword;
        this.category = builder.category;
        this.province = builder.province;
        this.startDate = builder.startDate;
        this.endDate = builder.endDate;
    }

    // Getters
    public String getKeyword() {
        return keyword;
    }

    public CategoryEnum getCategory() {
        return category;
    }

    public String getProvince() {
        return province;
    }

    public long getStartDate() {
        return startDate;
    }

    public long getEndDate() {
        return endDate;
    }

    // Kiểm tra khoảng thời gian
    public boolean isValidDateRange() {
        return startDate <= endDate;
    }

    // Kiểm tra lễ hội có thỏa mãn điều kiện lọc không
    public boolean matches(Festival festival) {

        if (festival == null) {
            return false;
        }

        // Lọc theo từ khóa
        if (keyword != null && !keyword.trim().isEmpty()) {

            String searchText = keyword.toLowerCase().trim();

            boolean matchName =
                    festival.getName() != null &&
                    festival.getName().toLowerCase()
                            .contains(searchText);

            boolean matchDescription =
                    festival.getDescription() != null &&
                    festival.getDescription().toLowerCase()
                            .contains(searchText);

            if (!matchName && !matchDescription) {
                return false;
            }
        }

        // Lọc theo danh mục
        if (category != null &&
                festival.getCat() != category) {
            return false;
        }

        // Lọc theo tỉnh/thành phố
        if (province != null && !province.trim().isEmpty()) {

            if (festival.getLocation() == null ||
                    festival.getLocation().getAddress() == null) {
                return false;
            }

            String festivalProvince =
                    festival.getLocation()
                            .getAddress()
                            .getProvince();

            if (festivalProvince == null ||
                    !festivalProvince.equalsIgnoreCase(
                            province.trim()
                    )) {
                return false;
            }
        }

        // Lọc theo khoảng thời gian:
        // Festival giao với khoảng ngày tìm kiếm
        if (festival.getStartDate() > endDate ||
                festival.getEndDate() < startDate) {
            return false;
        }

        return true;
    }

    // Builder Design Pattern
    public static class Builder {

        private String keyword;
        private CategoryEnum category;
        private String province;

        private long startDate = 0L;
        private long endDate = Long.MAX_VALUE;

        public Builder setKeyword(String keyword) {
            this.keyword = keyword;
            return this;
        }

        public Builder setCategory(CategoryEnum category) {
            this.category = category;
            return this;
        }

        public Builder setProvince(String province) {
            this.province = province;
            return this;
        }

        public Builder setStartDate(long startDate) {
            this.startDate = startDate;
            return this;
        }

        public Builder setEndDate(long endDate) {
            this.endDate = endDate;
            return this;
        }

        public Builder setDateRange(
                long startDate,
                long endDate
        ) {
            this.startDate = startDate;
            this.endDate = endDate;
            return this;
        }

        public FilterCriteria build() {

            if (startDate > endDate) {
                throw new IllegalArgumentException(
                        "Ngày bắt đầu phải nhỏ hơn hoặc bằng ngày kết thúc"
                );
            }

            return new FilterCriteria(this);
        }
    }
}
