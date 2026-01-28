package util;

import entity.HoaDonCT;
import entity.SanPhamCT;
import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.sql.Date;
import java.util.ArrayList;
import java.util.List;

public class XQuery {

    public static <B> B getSingleBean(Class<B> beanClass, String sql, Object... values) {
        List<B> list = getBeanList(beanClass, sql, values);
        return list.isEmpty() ? null : list.get(0);
    }

    public static <B> List<B> getBeanList(Class<B> beanClass, String sql, Object... values) {
        List<B> list = new ArrayList<>();
        try (ResultSet rs = XJdbc.executeQuery(sql, values)) {
            while (rs.next()) {
                list.add(readBean(rs, beanClass));
            }
        } catch (Exception ex) {
            throw new RuntimeException("Lỗi truy vấn: " + ex.getMessage(), ex);
        }
        return list;
    }

    private static <B> B readBean(ResultSet rs, Class<B> beanClass) throws Exception {
        B bean = beanClass.getDeclaredConstructor().newInstance();
        Method[] methods = beanClass.getMethods();  // dùng getMethods() để lấy cả public methods (kể cả từ superclass)

        for (Method method : methods) {
            String methodName = method.getName();
            if (methodName.startsWith("set") && method.getParameterCount() == 1) {
                String fieldName = methodName.substring(3);
                String columnName = fieldName.substring(0, 1).toLowerCase() + fieldName.substring(1);

                try {
                    Object value = rs.getObject(columnName);

                    if (value != null) {
                        Class<?> paramType = method.getParameterTypes()[0];
                        Object convertedValue = convertValue(value, paramType);
                        method.invoke(bean, convertedValue);
                    }
                } catch (SQLException e) {
                    System.err.printf("⚠ Không tìm thấy cột '%s', bỏ qua.%n", columnName);
                } catch (IllegalArgumentException ex) {
                    System.err.printf("⚠ Không thể set giá trị cho '%s': %s%n", columnName, ex.getMessage());
                }
            }
        }
        return bean;
    }

    private static Object convertValue(Object value, Class<?> targetType) {
        if (value == null) {
            return null;
        }

        try {
            if (targetType == int.class || targetType == Integer.class) {
                if (value instanceof Number) {
                    return ((Number) value).intValue();
                }
                return Integer.parseInt(value.toString());
            } else if (targetType == long.class || targetType == Long.class) {
                if (value instanceof Number) {
                    return ((Number) value).longValue();
                }
                return Long.parseLong(value.toString());
            } else if (targetType == float.class || targetType == Float.class) {
                if (value instanceof Number) {
                    return ((Number) value).floatValue();
                }
                return Float.parseFloat(value.toString());
            } else if (targetType == double.class || targetType == Double.class) {
                if (value instanceof Number) {
                    return ((Number) value).doubleValue();
                }
                return Double.parseDouble(value.toString());
            } else if (targetType == BigDecimal.class) {
                if (value instanceof BigDecimal) {
                    return value;
                }
                return new BigDecimal(value.toString());
            } else if (targetType == LocalDate.class) {
                if (value instanceof Date) {
                    return ((Date) value).toLocalDate();
                } else if (value instanceof java.sql.Timestamp) {
                    return ((java.sql.Timestamp) value).toLocalDateTime().toLocalDate();
                } else if (value instanceof String) {
                    return LocalDate.parse((String) value);
                }
            } else if (targetType == boolean.class || targetType == Boolean.class) {
                if (value instanceof Boolean) {
                    return value;
                }
                if (value instanceof Number) {
                    return ((Number) value).intValue() != 0;
                }
                if (value instanceof String) {
                    return Boolean.parseBoolean((String) value);
                }
            } else if (targetType == String.class) {
                return value.toString();
            }
        } catch (NumberFormatException e) {
            System.err.printf("⚠ Lỗi chuyển đổi giá trị '%s' sang %s%n", value, targetType.getSimpleName());
            return null; // hoặc bạn có thể ném ngoại lệ hoặc xử lý tùy ý
        }

        return value; // fallback
    }

    // Các phương thức update tạm thời chưa dùng
    public static int update(String INSERT_SQL, String loaiGiamGia, LocalDate ngayTao, LocalDate ngayHetHan, float giaTriGiam, float mucGiamToiDa, String dieuKien) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    public static void update(String update, String loaiGiamGia, LocalDate ngayTao, LocalDate ngayHetHan, float giaTriGiam, float mucGiamToiDa, String dieuKien, int maPhieu) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    public static void update(String delete, int maPhieu) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    public static List<HoaDonCT> getListBean(String sql, HoaDonCT hoaDonCT, int maHD) {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

    public static Object getSingleValue(String sql, Object... args) {
        try {
            ResultSet rs = XJdbc.executeQuery(sql, args);
            if (rs.next()) {
                return rs.getObject(1);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return null;
    }

    public static SanPhamCT getBean(Class<SanPhamCT> aClass, String sql, String maSPCT) {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

}
