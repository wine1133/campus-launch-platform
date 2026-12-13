package com.campus.launch.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface CertificationReviewExtension {
    @Update("UPDATE certification SET status=#{status},review_note=#{reviewNote},reviewer_id=#{reviewerId},reviewed_at=NOW() WHERE id=#{id}")
    int reviewCertification(@Param("id") Long id,@Param("status") String status,@Param("reviewNote") String reviewNote,@Param("reviewerId") Long reviewerId);
}
