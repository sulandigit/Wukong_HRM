package com.kakarote.hrm.utils;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.convert.Convert;
import cn.hutool.core.util.StrUtil;
import com.kakarote.hrm.constant.ConditionType;
import com.kakarote.hrm.constant.FieldTypeEnum;
import com.kakarote.hrm.constant.IsEnum;
import com.kakarote.hrm.entity.BO.QueryFilterFieldBO;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @Description: 自定义字段工具类
 * @author: hmb
 * @date: 2020-05-14 18:46
 */
public final class FieldUtil {

    private FieldUtil() {
    }

    public static Object convertFieldValue(Integer type, Object objValue, Integer isFixed) {
        if (Objects.equals(type, FieldTypeEnum.NUMBER.getValue())
                || (Objects.equals(type, FieldTypeEnum.SELECT.getValue()) && Objects.equals(isFixed, IsEnum.YES.getValue()))) {
            return Convert.toInt(objValue);
        }
        return Convert.toStr(objValue);
    }

    /**
     * 高级筛选条件转换
     *
     * @param filterList 筛选条件列表
     * @return SQL条件列表
     */
    public static List<String> transferSqlCondition(List<QueryFilterFieldBO> filterList) {
        List<String> queryList = new ArrayList<>();
        if (CollUtil.isEmpty(filterList)) {
            return queryList;
        }
        for (QueryFilterFieldBO filterFieldBO : filterList) {
            ConditionType conditionTypeEnum = ConditionType.parse(filterFieldBO.getConditionType());
            List<String> values = filterFieldBO.getValue();
            String name = filterFieldBO.getName();
            FieldTypeEnum fieldTypeEnum = FieldTypeEnum.parse(filterFieldBO.getType());

            boolean hasValues = CollUtil.isNotEmpty(values);
            boolean isNullCheck = conditionTypeEnum == ConditionType.IS_NULL || conditionTypeEnum == ConditionType.IS_NOT_NULL;
            boolean isDateRange = conditionTypeEnum == ConditionType.DATE || conditionTypeEnum == ConditionType.DATETIME;

            if (!hasValues && !isNullCheck && !isDateRange) {
                continue;
            }

            StringBuilder conditions = new StringBuilder();
            conditions.append(" and ").append(name);

            if (fieldTypeEnum == FieldTypeEnum.CHECKBOX) {
                String checkboxCondition = buildCheckboxCondition(conditionTypeEnum, values, name);
                if (StrUtil.isNotEmpty(checkboxCondition)) {
                    queryList.add(checkboxCondition);
                    continue;
                }
            }

            String condition = buildCondition(conditionTypeEnum, values, conditions);
            if (StrUtil.isNotEmpty(condition)) {
                queryList.add(condition);
            }
        }
        return queryList;
    }

    private static String buildCheckboxCondition(ConditionType conditionType, List<String> values, String name) {
        if (conditionType == ConditionType.CONTAINS && CollUtil.isNotEmpty(values)) {
            StringBuilder conditions = new StringBuilder(" and ").append(name).append(" is not null");
            for (String option : values) {
                conditions.append(" and find_in_set('").append(escapeSqlValue(option)).append("', ").append(name).append(")");
            }
            return conditions.toString();
        } else if (conditionType == ConditionType.IS && CollUtil.isNotEmpty(values)) {
            List<String> sortedValues = values.stream().sorted().collect(Collectors.toList());
            String joinedValue = escapeSqlValue(CollUtil.join(sortedValues, ","));
            return " and " + name + " = '" + joinedValue + "'";
        }
        return null;
    }

    private static String buildCondition(ConditionType conditionType, List<String> values, StringBuilder conditions) {
        switch (conditionType) {
            case IS:
                conditions.append(" = '").append(escapeSqlValue(values.get(0))).append("'");
                break;
            case IS_NOT:
                conditions.append(" != '").append(escapeSqlValue(values.get(0))).append("'");
                break;
            case CONTAINS:
                conditions.append(" like '%").append(escapeSqlLikeValue(values.get(0))).append("%'");
                break;
            case NOT_CONTAINS:
                conditions.append(" not like '%").append(escapeSqlLikeValue(values.get(0))).append("%'");
                break;
            case IS_NULL:
                conditions.append(" is null");
                break;
            case IS_NOT_NULL:
                conditions.append(" is not null");
                break;
            case GT:
                conditions.append(" > ").append(escapeSqlNumericValue(values.get(0)));
                break;
            case EGT:
                conditions.append(" >= ").append(escapeSqlNumericValue(values.get(0)));
                break;
            case LT:
                conditions.append(" < ").append(escapeSqlNumericValue(values.get(0)));
                break;
            case ELT:
                conditions.append(" <= ").append(escapeSqlNumericValue(values.get(0)));
                break;
            case IN:
                conditions.append(" in (").append(escapeSqlInValues(values.get(0))).append(")");
                break;
            case NOT_IN:
                conditions.append(" not in (").append(escapeSqlInValues(values.get(0))).append(")");
                break;
            case DATE:
                if (values.size() >= 2) {
                    conditions.append(" between '").append(escapeSqlValue(values.get(0))).append("' and '").append(escapeSqlValue(values.get(1))).append("'");
                } else if (values.size() == 1) {
                    conditions.append(" = '").append(escapeSqlValue(values.get(0))).append("'");
                }
                break;
            case DATETIME:
                if (values.size() >= 2) {
                    conditions.append(" between '").append(escapeSqlValue(values.get(0))).append("' and '").append(escapeSqlValue(values.get(1))).append("'");
                }
                break;
            default:
                return null;
        }
        return conditions.toString();
    }

    /**
     * 转义SQL字符串值，防止SQL注入
     */
    private static String escapeSqlValue(String value) {
        if (value == null) {
            return "";
        }
        return value.replace("\\", "\\\\")
                .replace("'", "\\'")
                .replace("\"", "\\\"")
                .replace("\r", "\\r")
                .replace("\n", "\\n")
                .replace("\t", "\\t")
                .replace("\b", "\\b")
                .replace("\0", "\\0");
    }

    /**
     * 转义LIKE语句中的特殊字符
     */
    private static String escapeSqlLikeValue(String value) {
        if (value == null) {
            return "";
        }
        String escaped = escapeSqlValue(value);
        return escaped.replace("%", "\\%").replace("_", "\\_");
    }

    /**
     * 转义数值类型，确保只包含合法数字字符
     */
    private static String escapeSqlNumericValue(String value) {
        if (value == null) {
            return "0";
        }
        String trimmed = value.trim();
        if (trimmed.matches("-?\\d+(\\.\\d+)?")) {
            return trimmed;
        }
        return "0";
    }

    /**
     * 转义IN语句中的值
     */
    private static String escapeSqlInValues(String value) {
        if (value == null) {
            return "";
        }
        String[] parts = value.split(",");
        StringBuilder result = new StringBuilder();
        for (int i = 0; i < parts.length; i++) {
            if (i > 0) {
                result.append(",");
            }
            result.append("'").append(escapeSqlValue(parts[i].trim())).append("'");
        }
        return result.toString();
    }
}