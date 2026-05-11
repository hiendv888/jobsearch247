package vn.yotel.jobsearch247.nlp.util;

import java.util.Properties;

import edu.stanford.nlp.ie.crf.CRFClassifier;
import edu.stanford.nlp.ling.CoreLabel;
import edu.stanford.nlp.sequences.SeqClassifierFlags;
import edu.stanford.nlp.util.StringUtils;

public class CoreNLP {

	public static void main(String[] args) {
		String modelOutPath = "/home/hiendv/vi-ner-model.ser.gz";
		String prop = "/home/hiendv/workspace/workspace-java/jobsearch247/jobsearch247-nlp/src/main/resources/properties/nlp.properties";
		String trainingFilepath = "/home/hiendv/workspace/YOTEL/Jobsearch/data/model/awdCWxs6eUQLrEDALdT9IPW7R9Wu-hiendv_file1.tsv";
		trainAndWrite(modelOutPath, prop, trainingFilepath);

//		String trainingFilepath = "/home/apps/job-search-247/data/ner/vi-ner-model.ser.gz";
//		CRFClassifier model = getModel(trainingFilepath);
//		String[] tests = new String[] {"🏡 Công_ty phân_lân nung chảy Văn_Điển - Thanh_Trì - Hà_Nội 💥 TUYỂN 20 LAO_ĐỘNG PHỔ_THÔNG 👉 10 nam đứng máy sản_xuất - YC : Tốt_nghiệp cấp 2 ... 👉 10 nam bốc_xếp - YC : Sức_khỏe tốt 🌳 Thu_nhập : Từ 8 - 11 tr/ tháng 🌳 Đóng bảo_hiểm đầy_đủ 🌳 Các khoản thưởng_quý  , năm  , lễ tết 🕘 Thời_gian Làm xoay 3 ca 8 tiếng ; 7 h - 15h  ,15 h - 23h  ,23 h - 7h 💓 Có_ăn 2 bữa / 1 ca 🍀 Yêu_cầu hồ_sơ : Sơ_yếu lý_lịch  , Chứng_minh_thư  hoặc căn_cước  công_chứng 💦 Đăng_ký phỏng_vấn Phòng Hành_chính - Nhân_Sự 👉 Anh Hưng 0968385839 🌹 Tuyển CTV tuyển_dụng - chưa có kinh_nghiệm được đào_tạo 🌹 Thu_nhập hấp_dẫn - Hoa_hồng rõ_ràng 💓 Mọi_người tham_gia vào group để phát_triển cộng_đồng các công_nhân đi_làm xa_nhà nhé 💓 🇻 🇳 Link group : 👉 https : //www.facebook.com / groups/171991806691337/", 
//				"Cần_gấp 4 thợ - 2 phụ điện nc Tg : 8 tiếng  , bao ăn ở Thợ : xem tay_nghề ... Phụ : 200k có cmnd đi_làm ngay  , gọi 0386874305\n" + 
//				"CẦN 01 NV AN_NINH ĐI_LÀM NGAYĐịa chỉ : 216 Trần Duy HưngYêu cầu : Nam  , 18-35 tuổi  , cao 1m68 trở_lên  , không có hình xăm khu_vực hởLương  từ 7tr  + Thưởng Lễ tết  , BHXH ... Liên_hệ : Ms. Hương 0906 230 155  Trực_tiếp ko qua trung_gian hay công_ty bảo_vệ ",
//				"TUYỂN_DỤNG NHÂN_VIÊN TELESALE – CHĂM_SÓC KHÁCH_HÀNG Văn_phòng Đại_lý Dai - ichi Life Việt_Nam – G.A Bình_Tân - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - Mô_tả công_việc : - Gọi_điện_thoại chăm_sóc khách_hàng cũ và mới  có sẵn data  ... . · Mời khách tham_dự hội_thảo của_công ty. · Hỗ_trợ tư_vấn sản_phẩm cho khách_hàng qua điện thoại. · Đặt cuộc hẹn và hỗ_trợ tư_vấn khách_hàng trực tiếp. - Thiết_lập mở_rộng các mối quan_hệ cá nhân. - Liên_lạc với khách_hàng thường_xuyên để cập_nhật thông tin. - Hỗ_trợ và thực_hiện các công_việc khác theo yêu_cầu của cấp trên. - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - Quyền_lợi chung : - Mức_lương : Trao_đổi cụ_thể khi phỏng_vấn · Full time : Lương_cứng : 4  ,000  ,000 - 6  ,000  ,000/tháng +  5 - 10 hoa_hồng + thưởng kinh_doanh + thưởng nóng. · Part time : lương thỏa_thuận +  hoa_hồng + thưởng hiệu_quả công_việc  có_thể xoay ca  . - Được xem_xét mức lương dựa_theo năng_lực làm việc. - Đối_với tư_vấn chuyên_nghiệp - kinh_nghiệm : Hoa_hồng : 40 - 60  . - Thưởng kinh_doanh hàng_tháng  , quý  , năm. - Được đào_tạo  , hỗ_trợ và hướng_dẫn kĩ_năng giao_tiếp và tư_vấn khách_hàng qua điện thoại. - Môi_trường làm_việc chuyên_nghiệp  , ổn_định lâu dài. - Đồng_nghiệp hòa đồng  , luôn được giao_lưu  , trao dồi kỹ_năng . - Được nghỉ các ngày_Lễ  , Tết theo quy_định nhà nước. - Du_lịch trong và ngoài nước_hàng năm. - Chế_độ đãi_ngộ cho nhân_viên giỏi. - Quy_trình thăng_tiến rõ ràng. - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - Hình_thức và thời_gian làm_việc : - Toàn thời_gian / Part time - Làm_việc giờ hành_chính : Sáng 8h30-12h  , chiều 13h45-17h15  Từ thứ 2 đến thứ 7  . - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - Cách_thức ứng_tuyển : - Gửi CV đến mail : ltkhuyen1211 @ gmail.com - Hoặc liên_hệ trực_tiếp qua hotline : 0962.932.219  Ms. Huyền  . Địa_chỉ văn_phòng : - 288/7 Lê Văn Quới  , P . Bình_Hưng Hòa A  , Q . Bình_Tân  , TP. HCM .",
//				"TUYỂN NHÂN_VIÊN GIAO_HÀNG  NAM + NỮ  - Địa_điểm : các quận nội_thành Hà_Nội  Ba Đình  , Đống Đa  , Hà Đông  , Thanh_Xuân  , Từ Liêm  , Hoàn_Kiếm  , Long_Biên  , HBT  , Cầu_Giấy  , Tây Hồ  ,  - Thời_gian : : có_thể đăng_ký làm Full time hoặc Part time  , thời_gian linh_hoạt  , chủ_động trong công việc. rảnh làm bận nghỉ phù_hợp với sinh_viên và nhân_viên văn_phòng muốn làm thêm_giờ ... - Lương : part time : 5-6 triệu + thưởng mỗi tuần full time : 9-10 triệu + thưởng mỗi tuần lương_ăn theo đơn có_thể hơn theo năng_lực - Hàng của các trang thương_mại điện_tử  lazada  , sen đỏ  , shopee  nhỏ gọn  , treo xe. - Thủ_tục đăng kí nhanh_gọn  , có_thể đi_làm luôn - chỉ cần có xe và đủ 18 tuổi - Quan_tâm chủ_động inbox mình sẽ tư_vấn cụ_thể công_việc",
//				"Tập_đoàn Viettel tuyển NV VĂN_PHÒNG làm giờ hành chính.Thu nhập 6.800.000/tháng ... Ko y / c kinh_nghiệm ... Tập_đoàn Viettel tuyển NV VĂN_PHÒNG làm giờ hành chính.Thu nhập 6.800.000/tháng ... Ko y / c kinh_nghiệm ...",
//				"CÔNG_TY CPTM CTC VIỆT NAM  CAO_MINH JSC NHÀ PHÂN_PHỐI GẠCH ỐP_LÁT - KV HÀ_NỘI TUYỂN_DỤNG BỐC XẾP GẠCH ỐP_LÁT - Số_lượng : 04 người - Thời_gian : Full time ... - Lương : 7  ,5 triệu - Yêu_cầu : SỨc khỏe tốt  , Trung_thực  , nhiệt_tình  , trách_nhiệm với công việc. - Quyền_lợi : Có chỗ ở  , đóng BHXH và các chế_độ khác theo quy định. - Địa_điểm : Thôn Dền  , Di trạch  , Hoài_Đức  , Hà_Nội  Sau trung_tâm huấn_luyện TDTT Quốc_Gia  . - Ứng_viên liên_hệ trực_tiếp sđt : 0936088979  Mr Tuyến  để biết thêm thông_tin chi_tiết .\n" + 
//				"🌸 Tuyển  đào_tạo công_nhân Điện  bằng_cấp 3  .Miễn phí + đi_làm lương 15 triệu / tháng.Gọi / Zalo : 096.304.85.85 ☂ 🌸 Tuyển  đào_tạo công_nhân Điện  bằng_cấp 3  .Miễn phí + đi_làm lương 15 triệu / tháng.Gọi / Zalo : 096.304.85.85 ☂ 🌸 Hiring  Training Electric Workers  high school diploma  . Free + go to work salary 15 million / month. Call / Zalo : 096.304.85.85",
//				"TUYỂN_DỤNG CÔNG_TY TNHH TM DV VÀ XNK ĐỨC TÂM Cần 02 nam vận_hành máy_móc trên dây_chuyền sản_xuất các linh_kiện điện_tử  , lắp_ráp đèn LED các loại. Địa_chỉ : Số 86  , Ngõ 1  , Thanh_trì  , Cầu_bươu  , Thanh_Liệt  , Hà_Nội Yêu_cầu : - Nam từ 18 tuổi trở_lên có sức_khỏe tốt ... . - Có nguyện_vọng làm_việc lâu_dài tại Công ty. Quyền_lợi được hưởng : Thu_nhập từ 6 - 8 triệu/ tháng. Thời_gian làm_việc : từ 8 h - 11h30  , 13 h - 17h30 ĐTLH : 0973 474 052",
//				"CÔNG_TY BĐS VẠN_PHÚC TUYỂN DỤNG. - Vị_trí : Nhân_viên kinh_doanh - Số_lượng cần tuyển : 10 MÔ_TẢ CÔNG_VIỆC : - Chủ_động đăng_tin trên các trang mạng uy_tín  , tiếp_nhận điện_thoại  , khai_thác thông_tin  , nhu_cầu của khách_hàng  , tư_vấn bán các sản_phẩm Bất_động_sản phong_phú có sẵn trong nguồn hàng Công_ty ... . - Tìm_kiếm khách_hàng  , khai_thác thông_tin  , nhu_cầu khách_hàng của riêng mình. - Tư_vấn các quy_trình pháp_lý  , thông_tin và cách_thức thực_hiện giao_dịch ... các bước chăm_sóc khách_hàng hiệu_quả  sẽ được đào_tạo  . - Chốt giao_dịch và hỗ_trợ khách hàng. - Tham_gia đào_tạo kỹ_năng và nghiệp_vụ chuyên_môn Bất_động sản. Quyền_lợi : - Linh_động thời_gian  , tự_chủ_công việc. - Được học_nghề và đào_tạo hoàn_toàn miễn_phí  , cầm_tay chỉ việc đến_khi có nghề. - Được sống và làm_việc trong môi_trường chuyên_nghiệp  , văn_minh  , sạch sẽ. - HOA_HỒNG CAO. Hưởng 75  hoa_hồng ngay_sau_khi giao_dịch thành_công + Thưởng doanh_số theo quy_định của_công ty. - Nguồn hàng phong_phú  , đa dạng. - Cơ_hội hợp_tác  , gắn_bó lâu_dài và thăng tiến. - Được tham_gia cùng công_ty về các hoạt_đông văn hóa  , du_lịch  , tâm_linh ... . hằng năm. YÊU_CẦU : - Tốt_nghiệp THPT trở_lên - Tuổi : không_giới_hạn - Đam_mê kinh_doanh bất_động_sản  , ham_học hỏi. - Chịu được áp_lực công_việc  , thái_độ làm_việc nghiêm túc. - Làm_việc toàn thời_gian với Bất_động sản. - Phong_cách thân_thiện  , lịch sự  , chuyên nghiệp. - Dám NGHĨ dám LÀM  , thái_độ cầu tiến. - Khả_năng giao_tiếp  , tự_tin trước đám đông. - Có Laptop cá_nhân  , smart phone  , phương_tiện_đi lại. - Chưa có kinh_nghiệm Công_ty sẽ đào_tạo theo giáo_trình  , cầm_tay chỉ việc. ĐỊA_CHỈ VP : P510 - Toà B3C khu đô_thị Nam_Trung Yên - Nguyễn Chánh LH : Anh Văn 0973881333",
//				" Hà_Nội  Tuyển 1 giúp_việc nấu_ăn và dọn_dẹp cho gia_đình 6 người.Lương 6 triệu  , nuôi ăn ở  có thưởng  .Liên hệ : 0354086798  Hà_Nội  Tuyển 1 giúp_việc nấu_ăn và dọn_dẹp cho gia_đình 6 người.Lương 6 triệu  , nuôi ăn ở  có thưởng  .Liên hệ : 0354086798  Hanoi  Recruit 1 helpers to cook and clean up for family of 6 people. Salary 6 million  , feed at  bonus  . Contact :   · Rate this translation", 
//				"ĐỊA_CHỈ 88 TÔ VĨNH_DIỆN THANH_XUÂN HÀ NỘI CẦN TUYỂN 3 BẠN SALES LƯƠNG THƯỞNG ĐẦY_ĐỦ IB HOẶC HOTLINE CHO MÌNH 0966308499 NHA MN\n" + 
//				"Tuyển bảo_vệ làm_tại Hoàng_Quốc_Việt Cầu_Giấy  , làm 7 h - 19h và 19 h - 7h lương 5  ,4 triệu  ,55 tuổi đổ lại lh 0364797516Tuyển bảo_vệ làm_tại Hoàng_Quốc_Việt Cầu_Giấy  , làm 7 h - 19h và 19 h - 7h lương 5  ,4 triệu  ,55 tuổi đổ lại lh 0364797516"};
//		for (String item : tests) {
//		  doTagging(model, item);
//		}
	}
	
	public static void trainAndWrite(String modelOutPath, String prop, String trainingFilepath) {
		   Properties props = StringUtils.propFileToProperties(prop);
		   props.setProperty("serializeTo", modelOutPath);
		   //if input use that, else use from properties file.
		   if (trainingFilepath != null) {
		       props.setProperty("trainFile", trainingFilepath);
		   }
		   SeqClassifierFlags flags = new SeqClassifierFlags(props);
		   CRFClassifier<CoreLabel> crf = new CRFClassifier<>(flags);
		   crf.train();
		   crf.serializeClassifier(modelOutPath);
		}

	public static CRFClassifier getModel(String modelPath) {
	    return CRFClassifier.getClassifierNoExceptions(modelPath);
	}
	
	public static String doTagging(CRFClassifier model, String input) {
	  input = input.trim();
	  String result = input;
	  result = model.classifyToString(input);
	  System.out.println(result);
	  return result;
	}
	
}
