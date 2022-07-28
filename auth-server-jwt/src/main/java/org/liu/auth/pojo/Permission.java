package org.liu.auth.pojo;

import com.fasterxml.jackson.annotation.JsonIdentityInfo;
import com.fasterxml.jackson.annotation.ObjectIdGenerators;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.NotFound;
import org.hibernate.annotations.NotFoundAction;

import javax.persistence.*;
import java.util.List;

/**
 * @Author lzs
 * @Date 2022/3/25 15:38
 **/
@Getter
@Setter
@Entity
public class Permission {
    @Id
    private Long id;
    private String name, tag, url, path, component, iconStyle;
    @JsonIdentityInfo(generator = ObjectIdGenerators.PropertyGenerator.class, property = "id")
    @JoinColumn(name = "parent_id")
    @ManyToOne
    @NotFound(action = NotFoundAction.IGNORE)//注意此处，因为此系统的设计没有parent时，parent_id=0
    private Permission parent;
    private Integer enable;
    @JsonIdentityInfo(generator = ObjectIdGenerators.PropertyGenerator.class, property = "id")
    @ManyToMany(mappedBy = "permissions", fetch = FetchType.LAZY)
    private List<Role> roles;
}
