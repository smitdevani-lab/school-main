package com.sms.util;

import static com.sms.enums.ResponseCode.ERR_OMS_0400;

import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.List;

import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.CollectionUtils;

import com.sms.enums.FilterConditionEnum;
import com.sms.enums.SortType;
import com.sms.model.RequestData;

import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Order;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;

public class SortSearchUtil {

    private SortSearchUtil() {
        throw new IllegalStateException("SortSearchUtil class invocation");
    }

    public static Specification<Object> buildFilterSortSpec(RequestData requestData, Class<?> entityClass) {

        return (root, query, criteriaBuilder) -> {
            query.distinct(true);
            if (CollectionUtils.isEmpty(requestData.getSort())) {
                // Default shorting
                query.orderBy(criteriaBuilder.asc(root.get("id")));
            } else {
                List<Order> orders = new ArrayList<>();
                requestData.getSort().forEach(sort -> orders.add(applySorting(root, criteriaBuilder, sort)));
                query.orderBy(orders);
            }
            // Apply filters
            try {
                ClauseBuilder clauseBuilder = ClauseBuilder.builder()
                        .filters(requestData.getFilter())
                        .criteriaBuilder(criteriaBuilder)
                        .root(root)
                        .build();

                Predicate finalPredicate;
                if ((!CollectionUtils.isEmpty(requestData.getFilter())) &&
                        requestData.getFilter().get(0).getCondition() != null &&
                        requestData.getFilter().get(0).getCondition().equals(FilterConditionEnum.OR)) {

                    finalPredicate = criteriaBuilder.or(clauseBuilder.getPredicates().toArray(new Predicate[0]));
                    // add delete predicate after OR operation
                    // Predicate deletedPredicate =
                    // criteriaBuilder.or(addExcludeDeletedRecordFilter(requestData,
                    // criteriaBuilder,root).getPredicates().toArray(new Predicate[0]));
                    // return criteriaBuilder.and(finalPredicate,deletedPredicate);
                    return finalPredicate;
                } else {
                    // add delete predicate by default if no filter is pass
                    // Predicate deletedPredicate =
                    // criteriaBuilder.or(addExcludeDeletedRecordFilter(requestData,
                    // criteriaBuilder,root).getPredicates().toArray(new Predicate[0]));
                    clauseBuilder = ClauseBuilder.builder()
                            .filters(requestData.getFilter())
                            .criteriaBuilder(criteriaBuilder)
                            .root(root)
                            .build();
                    // add clauseBuilder with deleted record filter by default otherwise this will
                    // return null
                    finalPredicate = criteriaBuilder.and(clauseBuilder.getPredicates().toArray(new Predicate[0]));
                    // return criteriaBuilder.and(finalPredicate,deletedPredicate);
                    return finalPredicate;
                }
            } catch (InvocationTargetException | IllegalAccessException e) {
                throw new IllegalArgumentException(ERR_OMS_0400.getMessage());
            }
        };
    }

    // public static ClauseBuilder addExcludeDeletedRecordFilter(RequestData
    // requestData,
    // CriteriaBuilder criteriaBuilder,Root root) {
    // Filter excludeDeletedRecordFilter = new Filter(RECORD_STATUS, Operator.ne,
    // RecordStatus.D,
    // FilterConditionEnum.AND);
    // List<Filter> filters = new ArrayList<>();
    // filters.add(excludeDeletedRecordFilter);

    // if (ObjectUtils.isNotEmpty(requestData.getFilter()))
    // requestData.getFilter().add(excludeDeletedRecordFilter);
    // else{
    // requestData.setFilter(filters);
    // }
    // return ClauseBuilder.builder()
    // .filters(filters)
    // .criteriaBuilder(criteriaBuilder)
    // .root(root)
    // .build();
    // }

    private static Order applySorting(Root<?> root, CriteriaBuilder criteriaBuilder, com.sms.model.Sort sort) {
        if (sort.getField() != null && !sort.getField().isEmpty()) {
            String[] nestedProperties = sort.getField().split("\\.");
            Path<?> sortPath = root;
            for (String nestedProperty : nestedProperties) {
                if (sortPath.get(nestedProperty) != null) {
                    sortPath = sortPath.get(nestedProperty);
                } else {
                    Join<?, ?> join = root.join(nestedProperty, JoinType.INNER); // Use INNER or LEFT depending on
                                                                                 // requirement
                    sortPath = join;
                }
            }

            return sort.getValue() == SortType.ASC ? criteriaBuilder.asc(sortPath) : criteriaBuilder.desc(sortPath);
        }
        return null;
    }

}
