package com.qr.implementation.controller;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.qr.implementation.pojo.QRDetailsPOJO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.nio.file.Path;
import java.nio.file.Paths;

@Slf4j
@Controller
@RequestMapping("/qr")
public class QRController {

	// -------------------------
	// ОТОБРАЖЕНИЕ ФОРМЫ
	// -------------------------
	@GetMapping
	public String qrForm(Model model) {

		model.addAttribute("qr", new QRDetailsPOJO());

		// select (основная техника)
		model.addAttribute("techniques",
				new String[]{"Маникюр", "Педикюр", "Татуаж", "Косметология", "Ламинирование", "Массаж"});

		// несколько техник (checkbox)
		model.addAttribute("checkboxTechniques",
				new String[]{"Обучение", "Брови", "УЗ-чистка", "Кератин", "Шугаринг"});

		return "qrDetails";
	}


	// -------------------------
	// СОЗДАНИЕ QR-КОДА
	// -------------------------
	@PostMapping
	public String generateQRCode(@ModelAttribute("qr") QRDetailsPOJO qr) {

		try {
			BufferedImage qrImage = generateQRCodeImage(qr);

			// Создание директории images если не существует
			File dir = new File("images");
			if (!dir.exists()) {
				if (!dir.mkdirs()) {
					log.error("Не удалось создать директорию: {}", dir.getAbsolutePath());
					throw new RuntimeException("Ошибка создания папки");
				}
			}

			// Путь к файлу
			File qrFile = new File(dir, qr.getName().trim() + ".jpg");

			// Запись изображения
			ImageIO.write(qrImage, "jpg", qrFile);

			log.info("QR-код сохранён: {}", qrFile.getAbsolutePath());

		} catch (Exception e) {
			log.error("Ошибка генерации QR-кода", e);
			return "redirect:/qr?error";
		}

		return "redirect:/qr?success";
	}


	// -------------------------
	// САМА ГЕНЕРАЦИЯ QR-КОДА
	// -------------------------
	private BufferedImage generateQRCodeImage(QRDetailsPOJO qr) throws Exception {

		String extras = qr.getExtraTechniques() != null
				? String.join(", ", qr.getExtraTechniques())
				: "";

		// текст внутри QR
		String text =
				"Имя: " + qr.getName() +
						"\nEmail: " + qr.getEmail_id() +
						"\nТелефон: " + qr.getMobileNo() +
						"\nТехника: " + qr.getTechnique() +
						"\nДоп. техники: " + extras;

		QRCodeWriter writer = new QRCodeWriter();
		BitMatrix matrix = writer.encode(text, BarcodeFormat.QR_CODE, 350, 350);

		return MatrixToImageWriter.toBufferedImage(matrix);
	}


	// -------------------------
	// СКАЧИВАНИЕ QR-КОДА
	// -------------------------
	@GetMapping("/download/{filename}")
	@ResponseBody
	public Resource downloadQR(@PathVariable String filename) throws Exception {
		Path filePath = Paths.get("images").resolve(filename);

		Resource resource = new UrlResource(filePath.toUri());
		if (!resource.exists()) {
			throw new RuntimeException("Файл не найден: " + filename);
		}

		return resource;
	}
}
