package com.psychological.common.excel;

import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.event.AnalysisEventListener;
import org.springframework.web.multipart.MultipartFile;


import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.List;

/**
 * Excel 解析工具类
 *
 * @author AI
 */
public final class ExcelUtils {

    private ExcelUtils() {
        // 私有构造函数，防止实例化
    }

    /**
     * 同步读取 Excel 文件（适合小数据量）
     *
     * @param file  MultipartFile 文件对象
     * @param clazz 映射实体类
     * @param <T>  泛型类型
     * @return 数据列表
     */
    public static <T> List<T> read(MultipartFile file, Class<T> clazz) throws IOException {
        return EasyExcel.read(file.getInputStream())
                .head(clazz)
                .sheet()
                .doReadSync();
    }

    /**
     * 同步读取 Excel 文件（适合小数据量）
     *
     * @param inputStream Excel 文件输入流
     * @param clazz     映射实体类
     * @param <T>       泛型类型
     * @return 数据列表
     */
    public static <T> List<T> read(InputStream inputStream, Class<T> clazz) {
        return EasyExcel.read(inputStream)
                .head(clazz)
                .sheet()
                .doReadSync();
    }

    /**
     * 同步读取 Excel 文件指定 Sheet（适合小数据量）
     *
     * @param file          MultipartFile 文件对象
     * @param clazz        映射实体类
     * @param sheetNo       Sheet 序号（从 1 开始）
     * @param headRowNumber 表头行号（从 1 开始）
     * @param <T>          泛型类型
     * @return 数据列表
     */
    public static <T> List<T> read(MultipartFile file, Class<T> clazz, Integer sheetNo, Integer headRowNumber) throws IOException {
        return EasyExcel.read(file.getInputStream())
                .head(clazz)
                .sheet(sheetNo)
                .headRowNumber(headRowNumber)
                .doReadSync();
    }

    /**
     * 同步读取 Excel 文件指定 Sheet（适合小数据量）
     *
     * @param inputStream   Excel 文件输入流
     * @param clazz        映射实体类
     * @param sheetNo      Sheet 序号（从 1 开始）
     * @param headRowNumber 表头行号（从 1 开始）
     * @param <T>          泛型类型
     * @return 数据列表
     */
    public static <T> List<T> read(InputStream inputStream, Class<T> clazz, Integer sheetNo, Integer headRowNumber) {
        return EasyExcel.read(inputStream)
                .head(clazz)
                .sheet(sheetNo)
                .headRowNumber(headRowNumber)
                .doReadSync();
    }

    /**
     * 同步读取 Excel 文件指定 Sheet 名称（适合小数据量）
     *
     * @param file          MultipartFile 文件对象
     * @param clazz        映射实体类
     * @param sheetName    Sheet 名称
     * @param headRowNumber 表头行号（从 1 开始）
     * @param <T>          泛型类型
     * @return 数据列表
     */
    public static <T> List<T> readBySheetName(MultipartFile file, Class<T> clazz, String sheetName, Integer headRowNumber) throws IOException {
        return EasyExcel.read(file.getInputStream())
                .head(clazz)
                .sheet(sheetName)
                .headRowNumber(headRowNumber)
                .doReadSync();
    }

    /**
     * 流式读取 Excel 文件（适合大数据量）
     *
     * @param file          MultipartFile 文件对象
     * @param clazz        映射实体类
     * @param headRowNumber 表头行号（从 1 开始）
     * @param listener     读取监听器
     * @param <T>         泛型类型
     */
    public static <T> void readWithStream(MultipartFile file, Class<T> clazz, Integer headRowNumber,
                                          AnalysisEventListener<T> listener) throws IOException {
        EasyExcel.read(file.getInputStream(), clazz, listener)
                .headRowNumber(headRowNumber)
                .registerReadListener(listener)
                .sheet()
                .doRead();
    }

    /**
     * 流式读取 Excel 文件（适合大数据量）
     *
     * @param inputStream   Excel 文件输入流
     * @param clazz        映射实体类
     * @param headRowNumber 表头行号（从 1 开始）
     * @param listener     读取监听器
     * @param <T>         泛型类型
     */
    public static <T> void readWithStream(InputStream inputStream, Class<T> clazz, Integer headRowNumber,
                                          AnalysisEventListener<T> listener) {
        EasyExcel.read(inputStream, clazz, listener)
                .headRowNumber(headRowNumber)
                .registerReadListener(listener)
                .sheet()
                .doRead();
    }

    /**
     * 写入 Excel 文件
     *
     * @param outputStream Excel 文件输出流
     * @param data        数据列表
     * @param clazz       映射实体类
     * @param <T>         泛型类型
     */
    public static <T> void write(OutputStream outputStream, List<T> data, Class<T> clazz) {
        EasyExcel.write(outputStream, clazz)
                .sheet()
                .doWrite(data);
    }

    /**
     * 写入 Excel 文件指定 Sheet
     *
     * @param outputStream Excel 文件输出流
     * @param data         数据列表
     * @param clazz        映射实体类
     * @param sheetName    Sheet 名称
     * @param <T>          泛型类型
     */
    public static <T> void write(OutputStream outputStream, List<T> data, Class<T> clazz, String sheetName) {
        EasyExcel.write(outputStream, clazz)
                .sheet(sheetName)
                .doWrite(data);
    }

}
