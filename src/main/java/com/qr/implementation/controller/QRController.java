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

	@GetMapping
	public String qrForm(Model model) {

		model.addAttribute("qr", new QRDetailsPOJO());

		model.addAttribute("categories",
				new String[]{"Школьная мебель", "Продукты питания", "Техника (компьютеры, телефоны и т.д.)"});

		return "qrDetails";
	}

	@PostMapping
	public String generateQRCode(@ModelAttribute("qr") QRDetailsPOJO qr) {
		try {
			BufferedImage qrImage = generateQRCodeImage(qr);

			File dir = new File("images");
			if (!dir.exists() && !dir.mkdirs()) {
				log.error("Не удалось создать директорию: {}", dir.getAbsolutePath());
				throw new RuntimeException("Ошибка создания папки");
			}

			File qrFile = new File(dir, qr.getProductName().trim() + ".jpg");
			ImageIO.write(qrImage, "jpg", qrFile);

			log.info("QR-код сохранён: {}", qrFile.getAbsolutePath());
		} catch (Exception e) {
			log.error("Ошибка генерации QR-кода", e);
			return "redirect:/qr?error";
		}

		return "redirect:/qr?success";
	}

	private BufferedImage generateQRCodeImage(QRDetailsPOJO qr) throws Exception {

		String text =
				"Поставщик: " + qr.getSupplier() +
						"\nТовар: " + qr.getProductName() +
						"\nЦена: " + qr.getPrice() +
						"\nТелефон: " + qr.getMobileNo() +
						"\nКатегория: " + qr.getCategory() +
						(qr.getDetails() != null && !qr.getDetails().isEmpty()
								? "\nХарактеристики: " + qr.getDetails()
								: "");

		QRCodeWriter writer = new QRCodeWriter();
		BitMatrix matrix = writer.encode(text, BarcodeFormat.QR_CODE, 350, 350);

		return MatrixToImageWriter.toBufferedImage(matrix);
	}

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
