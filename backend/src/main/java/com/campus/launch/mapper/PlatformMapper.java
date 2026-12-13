package com.campus.launch.mapper;

import org.apache.ibatis.annotations.*;

import java.util.List;
import java.util.Map;

@Mapper
public interface PlatformMapper {
    @Select("SELECT id,name,icon,description,sort_order AS sortOrder FROM category WHERE status=1 ORDER BY sort_order,id")
    List<Map<String,Object>> categories();

    @Select("SELECT id,title,subtitle,image_url AS imageUrl,link_url AS linkUrl FROM banner WHERE status=1 ORDER BY sort_order,id")
    List<Map<String,Object>> banners();

    @Select("""
<script>SELECT p.id,p.category_id AS categoryId,p.teacher_id AS teacherId,p.title,p.summary,p.cover_url AS coverUrl,
        p.stage,p.team_size AS teamSize,p.featured,p.view_count AS viewCount,p.created_at AS createdAt,
        c.name AS categoryName,u.real_name AS teacherName,
        (SELECT COUNT(*) FROM favorite f WHERE f.project_id=p.id) AS favoriteCount,
        (SELECT COUNT(*) FROM project_member pm WHERE pm.project_id=p.id) AS memberCount
        FROM project p JOIN category c ON c.id=p.category_id JOIN sys_user u ON u.id=p.teacher_id
        WHERE p.status='APPROVED'
        <if test='categoryId != null'>AND p.category_id=#{categoryId}</if>
        <if test='keyword != null and keyword != \"\"'>AND (p.title LIKE CONCAT('%',#{keyword},'%') OR p.summary LIKE CONCAT('%',#{keyword},'%'))</if>
        <if test='stage != null and stage != \"\"'>AND p.stage=#{stage}</if>
        ORDER BY p.featured DESC,p.created_at DESC LIMIT #{offset},#{size}</script>""")
    List<Map<String,Object>> projects(@Param("categoryId") Long categoryId,@Param("keyword") String keyword,
                                      @Param("stage") String stage,@Param("offset") int offset,@Param("size") int size);

    @Select("""
<script>SELECT COUNT(*) FROM project p WHERE p.status='APPROVED'
        <if test='categoryId != null'>AND p.category_id=#{categoryId}</if>
        <if test='keyword != null and keyword != \"\"'>AND (p.title LIKE CONCAT('%',#{keyword},'%') OR p.summary LIKE CONCAT('%',#{keyword},'%'))</if>
        <if test='stage != null and stage != \"\"'>AND p.stage=#{stage}</if></script>""")
    long countProjects(@Param("categoryId") Long categoryId,@Param("keyword") String keyword,@Param("stage") String stage);

    @Select("""
SELECT p.id,p.category_id AS categoryId,p.teacher_id AS teacherId,p.title,p.summary,p.cover_url AS coverUrl,p.description,p.innovation,
        p.stage,p.team_size AS teamSize,p.status,p.featured,p.view_count AS viewCount,p.created_at AS createdAt,c.name AS categoryName,u.real_name AS teacherName,
        (SELECT COUNT(*) FROM favorite f WHERE f.project_id=p.id) AS favoriteCount,
        (SELECT COUNT(*) FROM project_member pm WHERE pm.project_id=p.id) AS memberCount
        FROM project p JOIN category c ON c.id=p.category_id JOIN sys_user u ON u.id=p.teacher_id
        WHERE p.id=#{id} AND p.status='APPROVED'""")
    Map<String,Object> project(Long id);

    @Select("SELECT p.*,c.name AS categoryName,u.real_name AS teacherName FROM project p JOIN category c ON c.id=p.category_id JOIN sys_user u ON u.id=p.teacher_id WHERE p.id=#{id}")
    Map<String,Object> projectAny(Long id);

    @Select("SELECT pm.id,u.id AS userId,u.real_name AS realName,u.avatar,u.college,u.major,pm.role_in_project AS roleInProject FROM project_member pm JOIN sys_user u ON u.id=pm.user_id WHERE pm.project_id=#{projectId} ORDER BY pm.joined_at")
    List<Map<String,Object>> projectMembers(Long projectId);

    @Select("""
SELECT p.id,p.category_id AS categoryId,p.title,p.summary,p.cover_url AS coverUrl,p.stage,p.team_size AS teamSize,
        c.name AS categoryName,u.real_name AS teacherName FROM project p JOIN category c ON c.id=p.category_id JOIN sys_user u ON u.id=p.teacher_id
        WHERE p.status='APPROVED' ORDER BY p.featured DESC,p.view_count DESC,p.created_at DESC LIMIT #{limit}""")
    List<Map<String,Object>> featuredProjects(int limit);

    @Update("UPDATE project SET view_count=view_count+1 WHERE id=#{id}")
    int incrementProjectView(Long id);

    @Select("""
<script>SELECT p.*,c.name AS categoryName,
        (SELECT COUNT(*) FROM project_member pm WHERE pm.project_id=p.id) AS memberCount,
        (SELECT COUNT(*) FROM registration r WHERE r.project_id=p.id AND r.status='PENDING') AS pendingRegistrations
        FROM project p JOIN category c ON c.id=p.category_id WHERE p.teacher_id=#{teacherId}
        <if test='status != null and status != \"\"'>AND p.status=#{status}</if>
        ORDER BY p.created_at DESC</script>""")
    List<Map<String,Object>> teacherProjects(@Param("teacherId") Long teacherId,@Param("status") String status);

    @Insert("""
INSERT INTO project(category_id,teacher_id,title,summary,cover_url,description,innovation,stage,team_size,status,featured,created_by)
        VALUES(#{categoryId},#{teacherId},#{title},#{summary},#{coverUrl},#{description},#{innovation},#{stage},#{teamSize},#{status},#{featured},#{createdBy})""")
    @Options(useGeneratedKeys=true,keyProperty="id")
    int insertProject(Map<String,Object> project);

    @Update("""
UPDATE project SET category_id=#{categoryId},title=#{title},summary=#{summary},cover_url=#{coverUrl},description=#{description},
        innovation=#{innovation},stage=#{stage},team_size=#{teamSize},status=#{status},featured=#{featured} WHERE id=#{id}""")
    int updateProject(Map<String,Object> project);

    @Delete("DELETE FROM project WHERE id=#{id}")
    int deleteProject(Long id);

    @Select("SELECT id,title,organizer,level,start_date AS startDate,end_date AS endDate,registration_deadline AS registrationDeadline,cover_url AS coverUrl,status,created_at AS createdAt FROM competition ORDER BY registration_deadline ASC")
    List<Map<String,Object>> competitions();

    @Select("SELECT * FROM competition WHERE id=#{id}")
    Map<String,Object> competition(Long id);

    @Select("""
SELECT id,title,summary,cover_url AS coverUrl,pinned,published_at AS publishedAt,created_at AS createdAt FROM announcement
        WHERE status='PUBLISHED' ORDER BY pinned DESC,published_at DESC""")
    List<Map<String,Object>> announcements();

    @Select("SELECT id,title,summary,content,cover_url AS coverUrl,pinned,status,published_at AS publishedAt,created_at AS createdAt FROM announcement WHERE id=#{id} AND status='PUBLISHED'")
    Map<String,Object> announcement(Long id);

    @Select("""
SELECT id,title,summary,cover_url AS coverUrl,student_name AS studentName,project_name AS projectName,created_at AS createdAt
        FROM promotion WHERE status='PUBLISHED' ORDER BY created_at DESC""")
    List<Map<String,Object>> promotions();

    @Select("SELECT id,title,summary,content,cover_url AS coverUrl,student_name AS studentName,project_name AS projectName,status,created_at AS createdAt FROM promotion WHERE id=#{id} AND status='PUBLISHED'")
    Map<String,Object> promotion(Long id);

    @Select("""
SELECT q.id,q.title,q.content,q.view_count AS viewCount,q.status,q.created_at AS createdAt,u.id AS userId,u.real_name AS authorName,u.avatar,
        c.name AS categoryName,(SELECT COUNT(*) FROM answer a WHERE a.question_id=q.id) AS answerCount
        FROM question q JOIN sys_user u ON u.id=q.user_id LEFT JOIN category c ON c.id=q.category_id
        ORDER BY q.created_at DESC LIMIT #{offset},#{size}""")
    List<Map<String,Object>> questions(@Param("offset") int offset,@Param("size") int size);

    @Select("SELECT COUNT(*) FROM question")
    long countQuestions();

    @Select("""
SELECT q.id,q.title,q.content,q.view_count AS viewCount,q.status,q.created_at AS createdAt,u.real_name AS authorName,u.avatar,c.name AS categoryName,
        (SELECT COUNT(*) FROM answer a WHERE a.question_id=q.id) AS answerCount FROM question q
        JOIN sys_user u ON u.id=q.user_id LEFT JOIN category c ON c.id=q.category_id WHERE q.id=#{id}""")
    Map<String,Object> question(Long id);

    @Select("SELECT a.*,u.real_name AS authorName,u.avatar,u.role FROM answer a JOIN sys_user u ON u.id=a.user_id WHERE a.question_id=#{questionId} ORDER BY a.is_accepted DESC,a.created_at ASC")
    List<Map<String,Object>> answers(Long questionId);

    @Update("UPDATE question SET view_count=view_count+1 WHERE id=#{id}")
    int incrementQuestionView(Long id);

    @Insert("INSERT INTO question(user_id,category_id,title,content) VALUES(#{userId},#{categoryId},#{title},#{content})")
    @Options(useGeneratedKeys=true,keyProperty="id")
    int insertQuestion(Map<String,Object> question);

    @Insert("INSERT INTO answer(question_id,user_id,content) VALUES(#{questionId},#{userId},#{content})")
    @Options(useGeneratedKeys=true,keyProperty="id")
    int insertAnswer(Map<String,Object> answer);

    @Select("SELECT q.id,q.title,q.content,q.status,q.created_at AS createdAt,(SELECT COUNT(*) FROM answer a WHERE a.question_id=q.id) answerCount FROM question q WHERE q.user_id=#{userId} ORDER BY q.created_at DESC")
    List<Map<String,Object>> myQuestions(Long userId);

    @Select("SELECT id FROM favorite WHERE user_id=#{userId} AND project_id=#{projectId}")
    Long favoriteId(@Param("userId") Long userId,@Param("projectId") Long projectId);

    @Insert("INSERT INTO favorite(user_id,project_id) VALUES(#{userId},#{projectId})")
    int addFavorite(@Param("userId") Long userId,@Param("projectId") Long projectId);

    @Delete("DELETE FROM favorite WHERE user_id=#{userId} AND project_id=#{projectId}")
    int removeFavorite(@Param("userId") Long userId,@Param("projectId") Long projectId);

    @Select("""
SELECT f.created_at AS createdAt,p.id,p.title,p.summary,p.cover_url AS coverUrl,p.stage,c.name AS categoryName,u.real_name AS teacherName
        FROM favorite f JOIN project p ON p.id=f.project_id JOIN category c ON c.id=p.category_id JOIN sys_user u ON u.id=p.teacher_id
        WHERE f.user_id=#{userId} ORDER BY f.created_at DESC""")
    List<Map<String,Object>> favorites(Long userId);

    @Select("SELECT id FROM registration WHERE user_id=#{userId} AND project_id=#{projectId} AND ((competition_id IS NULL AND #{competitionId} IS NULL) OR competition_id=#{competitionId}) LIMIT 1")
    Long registrationId(@Param("userId") Long userId,@Param("projectId") Long projectId,@Param("competitionId") Long competitionId);

    @Insert("INSERT INTO registration(project_id,user_id,competition_id,reason,contact) VALUES(#{projectId},#{userId},#{competitionId},#{reason},#{contact})")
    @Options(useGeneratedKeys=true,keyProperty="id")
    int insertRegistration(Map<String,Object> registration);

    @Select("""
SELECT r.id,r.project_id AS projectId,r.competition_id AS competitionId,r.reason,r.contact,r.status,r.review_note AS reviewNote,r.created_at AS createdAt,
        p.title AS projectTitle,p.cover_url AS coverUrl,c.title AS competitionTitle,u.real_name AS teacherName
        FROM registration r JOIN project p ON p.id=r.project_id LEFT JOIN competition c ON c.id=r.competition_id JOIN sys_user u ON u.id=p.teacher_id
        WHERE r.user_id=#{userId} ORDER BY r.created_at DESC""")
    List<Map<String,Object>> myRegistrations(Long userId);

    @Delete("DELETE FROM registration WHERE id=#{id} AND user_id=#{userId} AND status='PENDING'")
    int deleteRegistration(@Param("id") Long id,@Param("userId") Long userId);

    @Select("""
<script>SELECT r.id,r.reason,r.contact,r.status,r.review_note AS reviewNote,r.created_at AS createdAt,
        p.id AS projectId,p.title AS projectTitle,p.cover_url AS coverUrl,
        u.id AS userId,u.real_name AS studentName,u.college,u.avatar,c.title AS competitionTitle
        FROM registration r JOIN project p ON p.id=r.project_id JOIN sys_user u ON u.id=r.user_id LEFT JOIN competition c ON c.id=r.competition_id
        WHERE p.teacher_id=#{teacherId} <if test='status != null and status != \"\"'>AND r.status=#{status}</if>
        ORDER BY r.created_at DESC</script>""")
    List<Map<String,Object>> teacherRegistrations(@Param("teacherId") Long teacherId,@Param("status") String status);

    @Select("SELECT r.id,p.teacher_id AS teacherId FROM registration r JOIN project p ON p.id=r.project_id WHERE r.id=#{id}")
    Map<String,Object> registrationOwner(Long id);

    @Update("UPDATE registration SET status=#{status},review_note=#{reviewNote},reviewer_id=#{reviewerId},reviewed_at=NOW() WHERE id=#{id}")
    int reviewRegistration(@Param("id") Long id,@Param("status") String status,@Param("reviewNote") String reviewNote,@Param("reviewerId") Long reviewerId);

    @Select("""
SELECT t.id,t.title,t.content,t.due_date AS dueDate,t.status,t.created_at AS createdAt,p.id AS projectId,p.title AS projectTitle,
        (SELECT COUNT(*) FROM task_submission s WHERE s.task_id=t.id) AS submissionCount
        FROM task t JOIN project p ON p.id=t.project_id WHERE t.teacher_id=#{teacherId}
        ORDER BY t.created_at DESC""")
    List<Map<String,Object>> teacherTasks(Long teacherId);

    @Select("SELECT t.id,t.project_id AS projectId,t.teacher_id AS teacherId,t.title,t.content,t.due_date AS dueDate,t.status,t.created_at AS createdAt,p.title AS projectTitle FROM task t JOIN project p ON p.id=t.project_id WHERE t.id=#{id}")
    Map<String,Object> task(Long id);

    @Insert("INSERT INTO task(project_id,teacher_id,title,content,due_date,status) VALUES(#{projectId},#{teacherId},#{title},#{content},#{dueDate},#{status})")
    @Options(useGeneratedKeys=true,keyProperty="id")
    int insertTask(Map<String,Object> task);

    @Update("UPDATE task SET project_id=#{projectId},title=#{title},content=#{content},due_date=#{dueDate},status=#{status} WHERE id=#{id} AND teacher_id=#{teacherId}")
    int updateTask(Map<String,Object> task);

    @Delete("DELETE FROM task WHERE id=#{id} AND teacher_id=#{teacherId}")
    int deleteTask(@Param("id") Long id,@Param("teacherId") Long teacherId);

    @Select("""
<script>SELECT s.id,s.task_id AS taskId,s.title,s.summary,s.file_url AS fileUrl,s.file_name AS fileName,s.status,s.review_note AS reviewNote,s.submitted_at AS submittedAt,
        t.title AS taskTitle,p.title AS projectTitle,u.id AS userId,u.real_name AS studentName,u.avatar
        FROM task_submission s JOIN task t ON t.id=s.task_id JOIN project p ON p.id=t.project_id JOIN sys_user u ON u.id=s.user_id
        WHERE p.teacher_id=#{teacherId} <if test='status != null and status != \"\"'>AND s.status=#{status}</if>
        ORDER BY s.submitted_at DESC</script>""")
    List<Map<String,Object>> teacherSubmissions(@Param("teacherId") Long teacherId,@Param("status") String status);

    @Select("SELECT s.id,p.teacher_id AS teacherId FROM task_submission s JOIN task t ON t.id=s.task_id JOIN project p ON p.id=t.project_id WHERE s.id=#{id}")
    Map<String,Object> submissionOwner(Long id);

    @Update("UPDATE task_submission SET status=#{status},review_note=#{reviewNote},reviewer_id=#{reviewerId},reviewed_at=NOW() WHERE id=#{id}")
    int reviewSubmission(@Param("id") Long id,@Param("status") String status,@Param("reviewNote") String reviewNote,@Param("reviewerId") Long reviewerId);

    @Select("""
SELECT t.id,t.title,t.content,t.due_date AS dueDate,t.status,t.created_at AS createdAt,p.id AS projectId,p.title AS projectTitle,
        s.id AS submissionId,s.status AS submissionStatus,s.submitted_at AS submittedAt
        FROM task t JOIN project p ON p.id=t.project_id
        LEFT JOIN task_submission s ON s.id=(SELECT MAX(s2.id) FROM task_submission s2 WHERE s2.task_id=t.id AND s2.user_id=#{userId})
        WHERE EXISTS(SELECT 1 FROM project_member pm WHERE pm.project_id=t.project_id AND pm.user_id=#{userId})
           OR EXISTS(SELECT 1 FROM registration r WHERE r.project_id=t.project_id AND r.user_id=#{userId} AND r.status='APPROVED')
        ORDER BY t.status='OPEN' DESC,t.due_date ASC""")
    List<Map<String,Object>> studentTasks(Long userId);

    @Select("""
SELECT t.id,t.project_id AS projectId,t.teacher_id AS teacherId,t.title,t.content,t.due_date AS dueDate,t.status,t.created_at AS createdAt,p.title AS projectTitle FROM task t JOIN project p ON p.id=t.project_id WHERE t.id=#{taskId}
        AND (EXISTS(SELECT 1 FROM project_member pm WHERE pm.project_id=t.project_id AND pm.user_id=#{userId})
        OR EXISTS(SELECT 1 FROM registration r WHERE r.project_id=t.project_id AND r.user_id=#{userId} AND r.status='APPROVED'))""")
    Map<String,Object> studentTask(@Param("taskId") Long taskId,@Param("userId") Long userId);

    @Insert("""
INSERT INTO task_submission(task_id,user_id,title,summary,file_url,file_name)
        VALUES(#{taskId},#{userId},#{title},#{summary},#{fileUrl},#{fileName})""")
    @Options(useGeneratedKeys=true,keyProperty="id")
    int insertSubmission(Map<String,Object> submission);

    @Select("""
SELECT s.*,t.title AS taskTitle,p.title AS projectTitle FROM task_submission s JOIN task t ON t.id=s.task_id JOIN project p ON p.id=t.project_id
        WHERE s.user_id=#{userId} ORDER BY s.submitted_at DESC""")
    List<Map<String,Object>> mySubmissions(Long userId);

    @Select("""
SELECT c.*,u.real_name AS teacherName,u.avatar,u.college FROM certification c JOIN sys_user u ON u.id=c.user_id
        WHERE c.user_id=#{userId} ORDER BY c.created_at DESC LIMIT 1""")
    Map<String,Object> latestCertification(Long userId);

    @Insert("INSERT INTO certification(user_id,type,real_name,id_card,organization,attachment_url) VALUES(#{userId},#{type},#{realName},#{idCard},#{organization},#{attachmentUrl})")
    @Options(useGeneratedKeys=true,keyProperty="id")
    int insertCertification(Map<String,Object> cert);

    @Select("""
SELECT
        (SELECT COUNT(*) FROM project WHERE teacher_id=#{teacherId}) AS projectCount,
        (SELECT COUNT(*) FROM registration r JOIN project p ON p.id=r.project_id WHERE p.teacher_id=#{teacherId} AND r.status='PENDING') AS pendingRegistrations,
        (SELECT COUNT(*) FROM task WHERE teacher_id=#{teacherId} AND status='OPEN') AS openTasks,
        (SELECT COUNT(*) FROM task t JOIN project p ON p.id=t.project_id WHERE p.teacher_id=#{teacherId} AND t.status='OPEN') AS taskCount""")
    Map<String,Object> teacherStats(Long teacherId);

    @Select("""
SELECT
        (SELECT COUNT(*) FROM project WHERE status='APPROVED') AS approvedProjects,
        (SELECT COUNT(*) FROM sys_user WHERE role='STUDENT' AND status=1) AS students,
        (SELECT COUNT(*) FROM sys_user WHERE role='TEACHER' AND status=1) AS teachers,
        (SELECT COUNT(*) FROM registration WHERE status='PENDING') AS pendingRegistrations,
        (SELECT COUNT(*) FROM question) AS questions,
        (SELECT COUNT(*) FROM competition WHERE status='PUBLISHED') AS competitions,
        (SELECT COUNT(*) FROM announcement WHERE status='PUBLISHED') AS announcements,
        (SELECT COUNT(*) FROM task_submission WHERE status='SUBMITTED') AS pendingSubmissions""")
    Map<String,Object> adminStats();

    @Select("SELECT c.name AS name,COUNT(p.id) AS value FROM category c LEFT JOIN project p ON p.category_id=c.id AND p.status='APPROVED' GROUP BY c.id,c.name ORDER BY c.sort_order")
    List<Map<String,Object>> projectCategoryChart();

    @Select("SELECT CASE status WHEN 'PENDING' THEN '待审核' WHEN 'APPROVED' THEN '已通过' WHEN 'REJECTED' THEN '未通过' ELSE status END AS name,COUNT(*) AS value FROM registration GROUP BY status")
    List<Map<String,Object>> registrationChart();

    @Select("SELECT DATE_FORMAT(created_at,'%Y-%m') AS name,COUNT(*) AS value FROM project GROUP BY DATE_FORMAT(created_at,'%Y-%m') ORDER BY name")
    List<Map<String,Object>> projectMonthlyChart();

    @Select("SELECT DATE_FORMAT(created_at,'%m-%d') AS name,COUNT(*) AS value FROM sys_user WHERE created_at>=DATE_SUB(NOW(),INTERVAL 30 DAY) GROUP BY DATE_FORMAT(created_at,'%m-%d') ORDER BY name")
    List<Map<String,Object>> userMonthlyChart();

    @Select("""
<script>
SELECT r.id,r.reason,r.contact,r.status,r.review_note AS reviewNote,r.created_at AS createdAt,
        p.id AS projectId,p.title AS projectTitle,p.cover_url AS coverUrl,
        u.id AS userId,u.real_name AS studentName,u.college,u.avatar,c.title AS competitionTitle
        FROM registration r JOIN project p ON p.id=r.project_id JOIN sys_user u ON u.id=r.user_id LEFT JOIN competition c ON c.id=r.competition_id
        WHERE 1=1 <if test='status != null and status != \"\"'>AND r.status=#{status}</if> ORDER BY r.created_at DESC</script>""")
    List<Map<String,Object>> allRegistrations(@Param("status") String status);

    @Select("""
<script>
SELECT s.id,s.task_id AS taskId,s.title,s.summary,s.file_url AS fileUrl,s.file_name AS fileName,s.status,s.review_note AS reviewNote,s.submitted_at AS submittedAt,
        t.title AS taskTitle,p.title AS projectTitle,u.id AS userId,u.real_name AS studentName,u.avatar
        FROM task_submission s JOIN task t ON t.id=s.task_id JOIN project p ON p.id=t.project_id JOIN sys_user u ON u.id=s.user_id
        WHERE 1=1 <if test='status != null and status != \"\"'>AND s.status=#{status}</if> ORDER BY s.submitted_at DESC</script>""")
    List<Map<String,Object>> allSubmissions(@Param("status") String status);

}
