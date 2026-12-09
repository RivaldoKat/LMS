package Learning.Management.System.service;

import Learning.Management.System.dto.UserResponseDTO;
import Learning.Management.System.entity.User;
import jakarta.servlet.ServletOutputStream;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.xssf.usermodel.XSSFFont;
import org.apache.poi.xssf.usermodel.XSSFRow;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.data.domain.Page;

import java.io.IOException;
import java.util.List;

import static org.apache.poi.ss.util.CellUtil.createCell;

public class ExcelExporterService {
    private XSSFWorkbook workbook;
    private XSSFSheet sheet;
    private Page<UserResponseDTO> users;

    public ExcelExporterService(Page<UserResponseDTO> users) {
        this.users = users;
        workbook = new XSSFWorkbook();
    }

    private void writeHeaderLine() {
        sheet = workbook.createSheet("Users");

        XSSFRow row = sheet.createRow(0);

        CellStyle style = workbook.createCellStyle();
        XSSFFont font = workbook.createFont();
        font.setBold(true);
        font.setFontHeight((short) 25);
        style.setFont(font);
        createCell(row, 0, "User ID", style);
        createCell(row, 1, "Name", style);
        createCell(row, 2, "Email", style);
        createCell(row, 3, "Roles", style);

    }

    private void writeDataLines() {
        int rowCount = 1;

        CellStyle style = workbook.createCellStyle();
        XSSFFont font = workbook.createFont();
        font.setFontHeight((short) 25);
        style.setFont(font);

        for (UserResponseDTO user: users) {
            XSSFRow row = sheet.createRow(rowCount++);
            int colIndex = 0;

            createCell(row, colIndex++, String.valueOf(user.getId()), style);
            createCell(row, colIndex++, user.getFirstName() + user.getLastName(), style);
            createCell(row, colIndex++, user.getEmail(), style);
            createCell(row, colIndex++, String.valueOf(user.getRole()), style);

        }


    }

    public void export(HttpServletResponse response) throws IOException {
        writeHeaderLine();
        writeDataLines();

        ServletOutputStream outputStream = response.getOutputStream();
        workbook.write(outputStream);
        workbook.close();

        outputStream.close();

    }
}
