package com.luvina.la.entity;

/**
 * Copyright(C) 2026 Luvina Software Company
 * <p>
 * Certification.java, 4/10/2026 nathu303
 */

import java.io.Serializable;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;
import lombok.Getter;
import lombok.Setter;

/**
 * Entity class đại diện cho bảng chứng chỉ (certifications) trong database.
 * Lớp này chứa thông tin chi tiết về các chứng chỉ/bằng cấp tiếng Nhật.
 * Mỗi chứng chỉ có một mức độ (level) tương ứng.
 *
 * @author nathu303
 * @since 1.0
 */
@Entity
@Table(name = "certifications")
@Getter
@Setter
public class Certification implements Serializable {

    private static final long serialVersionUID = 2896309029877820767L;

    /**
     * ID duy nhất của chứng chỉ (Primary Key).
     * Được tự động tăng bởi database (Auto Increment).
     * Giá trị không âm, duy nhất và bắt buộc.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "certification_id", unique = true, nullable = false)
    private Long certificationId;

    /**
     * Tên của chứng chỉ (ví dụ: Trình độ tiếng Nhật Cấp 1, Cấp 2, etc.).
     * Độ dài tối đa 50 ký tự.
     * Trường bắt buộc (NOT NULL).
     */
    @Column(name = "certification_name", nullable = false, length = 50)
    private String certificationName;

    /**
     * Mức độ/cấp bậc của chứng chỉ (1, 2, 3, 4, 5).
     * Giá trị 1 = Cao nhất (N1), 5 = Thấp nhất (N5).
     * Trường bắt buộc (NOT NULL).
     */
    @Column(name = "certification_level", nullable = false)
    private Integer certificationLevel;
}