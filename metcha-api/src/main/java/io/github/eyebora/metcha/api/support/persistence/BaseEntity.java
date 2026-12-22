package io.github.eyebora.metcha.api.support.persistence;

import java.time.Instant;
import java.util.UUID;

import org.hibernate.Hibernate;
import org.hibernate.annotations.UuidGenerator;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedBy;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import io.github.eyebora.metcha.api.support.meta.Field;
import io.github.eyebora.metcha.api.term.Term;
import jakarta.persistence.Column;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.Id;
import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.Transient;

/**
 * 모든 Entity의 부모.
 *
 * <ul>
 * <li>PK: UUIDv7(시간 순 정렬). 저장할 때 애플리케이션에서 만든다. 컬럼 타입은 {@code uuid}.</li>
 * <li>감사 컬럼: 등록·변경은 Spring Data Auditing이, 삭제는 {@link SoftDeleteListener}가 채운다.
 * 사용자 id와 시각은 {@link JpaAuditingConfig}가 정한다.</li>
 * <li>삭제: {@link #delete()}로 논리 삭제한다. 각 Entity에
 * {@code @SQLRestriction(BaseEntity.NOT_DELETED)}를 붙여 삭제된 행을 조회에서 뺀다.</li>
 * </ul>
 */
@MappedSuperclass
@EntityListeners({ AuditingEntityListener.class, SoftDeleteListener.class })
public abstract class BaseEntity {

	/** 삭제되지 않은 행만 조회하는 조건. 각 Entity의 {@code @SQLRestriction}에 쓴다. */
	public static final String NOT_DELETED = "deleted_at is null";

	@Id
	@UuidGenerator(style = UuidGenerator.Style.VERSION_7)
	@Field(value = Term.ID, required = true)
	private UUID id;

	@CreatedBy
	@Column(updatable = false)
	@Field(value = Term.CREATED_BY, required = true)
	private String createdBy;

	@CreatedDate
	@Column(updatable = false)
	@Field(value = Term.CREATED_AT, required = true)
	private Instant createdAt;

	@LastModifiedBy
	@Field(value = Term.UPDATED_BY, required = true)
	private String updatedBy;

	@LastModifiedDate
	@Field(value = Term.UPDATED_AT, required = true)
	private Instant updatedAt;

	@Field(Term.DELETED_BY)
	private String deletedBy;

	@Field(Term.DELETED_AT)
	private Instant deletedAt;

	@Transient
	private boolean deleteRequested;

	/**
	 * 논리 삭제한다. DAO의 delete*는 쓰지 않는다.
	 *
	 * <p>여기서 deleted_at에 임시 값을 넣어 Entity를 변경 상태로 만든다. 트랜잭션이 끝나 저장될 때
	 * {@link SoftDeleteListener}가 deleted_by, deleted_at을 감사 사용자와 {@code Clock} 시각으로 덮어쓴다.
	 */
	public void delete() {
		if (deletedAt == null) {
			this.deleteRequested = true;
			this.deletedAt = Instant.EPOCH;
		}
	}

	public boolean isDeleted() {
		return deletedAt != null;
	}

	void markDeleted(String by, Instant at) {
		if (deleteRequested) {
			this.deletedBy = by;
			this.deletedAt = at;
			this.deleteRequested = false;
		}
	}

	boolean isDeleteRequested() {
		return deleteRequested;
	}

	public UUID getId() {
		return id;
	}

	public String getCreatedBy() {
		return createdBy;
	}

	public Instant getCreatedAt() {
		return createdAt;
	}

	public String getUpdatedBy() {
		return updatedBy;
	}

	public Instant getUpdatedAt() {
		return updatedAt;
	}

	public String getDeletedBy() {
		return deletedBy;
	}

	public Instant getDeletedAt() {
		return deletedAt;
	}

	@Override
	public final boolean equals(Object o) {
		if (this == o) {
			return true;
		}
		if (o == null || Hibernate.getClass(this) != Hibernate.getClass(o)) {
			return false;
		}
		return id != null && id.equals(((BaseEntity) o).getId());
	}

	@Override
	public final int hashCode() {
		return Hibernate.getClass(this).hashCode();
	}
}
