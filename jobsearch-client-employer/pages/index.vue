<template>
  <section class="page-content-wrapper">
    <div class="top-content-wrapper">
      <div class="top-content block-wrapper">
        <div class="top-title">
          <div class="block-title">CÔNG CỤ TÌM KIẾM ỨNG VIÊN HIỆU QUẢ</div>
          <div class="top-title__secondary">
            Dành cho môn giới viên & bộ phận tuyển dụng
          </div>
        </div>
        <SearchFilter />
      </div>
    </div>
    <div class="main-content block-wrapper">
      <div class="main-content-left">
        <div class="introduce-block">
          <h2 class="block-title">
            <span>GIỚI THIỆU JOBSEARCH.VN</span>
          </h2>
          <div class="introduce-content">
            <div class="introduce-item">
              <img class="introduce-img-item" src="img/intro_1.jpg" />
              <div class="content-title">
                +5,000 tin chính chủ/ngày <br />từ Facebook
              </div>
              <div class="introduce-content-text">
                100% tin từ facebook đã được xác thực, được lọc từ 2,000 groups
                FB và 2,000,000 comments.
              </div>
            </div>
            <div class="introduce-item">
              <img class="introduce-img-item" src="img/intro_2.jpg" />
              <div class="content-title">
                Nguồn ứng viên mới nhất tại thời điểm hiện tại
              </div>
              <div class="introduce-content-text">
                Nguồn facebook, nhu cầu ứng tuyển luôn được cập nhật theo thời
                gian để đảm bảo độ chính xác, kịp thời.
              </div>
            </div>
            <div class="introduce-item">
              <img class="introduce-img-item" src="img/intro_3.jpg" />
              <div class="content-title">
                Thành viên VIP chỉ từ <br />60,000 đ/tháng
              </div>
              <div class="introduce-content-text">
                Xem không giới hạn tin ứng tuyển, được sử dụng đầy đủ chức năng
                tìm kiếm.
              </div>
            </div>
          </div>
        </div>
      </div>
      <div class="main-content-right">
        <div class="scan-rate block-infor-background">
          <div class="scan-rate-title block-infor-title">
            Thống kê tin ứng viên
          </div>
          <div class="scan-rate-content">
            <div class="scan-rate-items">
              <div class="scan-rate-item">
                <p class="scan-rate-item__value">5,000</p>
                <p class="scan-rate-item__title">7 ngày qua</p>
              </div>
              <div class="scan-rate-item">
                <p class="scan-rate-item__value">70,000</p>
                <p class="scan-rate-item__title">30 ngày qua</p>
              </div>
            </div>
            <div class="scan-rate-time">
              (Cập nhật 5 phút trước)
            </div>
          </div>
        </div>
      </div>
    </div>
    <div class="main-content block-wrapper">
      <div class="main-content-left">
        <div class="candidate-block">
          <h2 class="block-title">
            <span>ỨNG VIÊN MỚI NHẤT</span>
          </h2>
          <div class="candidate-content">
            <div class="candidate-item-wrapper">
              <div class="candidate-item">
                <div class="candidate-avatar">
                  <img class="avatar-img" src="img/business-man.svg" />
                </div>
                <div class="candidate-infor">
                  <div class="candidate-name">
                    <span class="candidate-name-value">Phan Văn Thành</span>
                    <span class="candidate-job-title"
                      >Nhân viên hành chính văn phòng</span
                    >
                  </div>
                  <div class="candidate-info-tbl-wrapper">
                    <table class="candidate-info-tbl">
                      <tr>
                        <td class="item-text-infor">
                          <img
                            src="img/salary-icon.svg"
                            class="candidate-infor-job-icon"
                          />
                          Mức lương :
                        </td>
                        <td class="item-text-value">Thỏa thuận</td>
                      </tr>
                      <tr>
                        <td class="item-text-infor">
                          <img
                            src="img/candidate-phone-icon.svg"
                            class="candidate-infor-job-icon"
                          />
                          Số điện thoại :
                        </td>
                        <td class="item-text-value infor-limit">
                          037 3498 0xx
                        </td>
                      </tr>
                      <tr>
                        <td class="item-text-infor">
                          <img
                            src="img/candidate-location-icon.svg"
                            class="candidate-infor-job-icon"
                          />
                          Địa chỉ :
                        </td>
                        <td class="item-text-value">Hà Nội</td>
                      </tr>
                      <tr>
                        <td class="item-text-infor">
                          <img
                            src="img/candidate-time-icon.svg"
                            class="candidate-infor-job-icon"
                          />
                          Cập nhật :
                        </td>
                        <td class="item-text-value">17/07/2020</td>
                      </tr>
                    </table>
                  </div>
                </div>
              </div>
              <div class="candidate-item">
                <div class="candidate-avatar">
                  <img class="avatar-img" src="img/business-woman.svg" />
                </div>
                <div class="candidate-infor">
                  <div class="candidate-name">
                    <span class="candidate-name-value">Lê Thị Huyền</span>
                    <span class="candidate-job-title">Nhân viên bán hàng</span>
                  </div>
                  <div class="candidate-info-tbl-wrapper">
                    <table class="candidate-info-tbl">
                      <tr>
                        <td class="item-text-infor">
                          <img
                            src="img/salary-icon.svg"
                            class="candidate-infor-job-icon"
                          />
                          Mức lương :
                        </td>
                        <td class="item-text-value">7,000,000 đ</td>
                      </tr>
                      <tr>
                        <td class="item-text-infor">
                          <img
                            src="img/candidate-phone-icon.svg"
                            class="candidate-infor-job-icon"
                          />
                          Số điện thoại :
                        </td>
                        <td class="item-text-value infor-limit">
                          037 3498 0xx
                        </td>
                      </tr>
                      <tr>
                        <td class="item-text-infor">
                          <img
                            src="img/candidate-location-icon.svg"
                            class="candidate-infor-job-icon"
                          />
                          Địa chỉ :
                        </td>
                        <td class="item-text-value">Hà Nội</td>
                      </tr>
                      <tr>
                        <td class="item-text-infor">
                          <img
                            src="img/candidate-time-icon.svg"
                            class="candidate-infor-job-icon"
                          />
                          Cập nhật :
                        </td>
                        <td class="item-text-value">17/07/2020</td>
                      </tr>
                    </table>
                  </div>
                </div>
              </div>
              <div class="candidate-item">
                <div class="candidate-avatar">
                  <img class="avatar-img" src="img/business-man.svg" />
                </div>
                <div class="candidate-infor">
                  <div class="candidate-name">
                    <span class="candidate-name-value">Phan Văn Thành</span>
                    <span class="candidate-job-title"
                      >Nhân viên hành chính văn phòng</span
                    >
                  </div>
                  <div class="candidate-info-tbl-wrapper">
                    <table class="candidate-info-tbl">
                      <tr>
                        <td class="item-text-infor">
                          <img
                            src="img/salary-icon.svg"
                            class="candidate-infor-job-icon"
                          />
                          Mức lương :
                        </td>
                        <td class="item-text-value">Thỏa thuận</td>
                      </tr>
                      <tr>
                        <td class="item-text-infor">
                          <img
                            src="img/candidate-phone-icon.svg"
                            class="candidate-infor-job-icon"
                          />
                          Số điện thoại :
                        </td>
                        <td class="item-text-value infor-limit">
                          037 3498 0xx
                        </td>
                      </tr>
                      <tr>
                        <td class="item-text-infor">
                          <img
                            src="img/candidate-location-icon.svg"
                            class="candidate-infor-job-icon"
                          />
                          Địa chỉ :
                        </td>
                        <td class="item-text-value">Hà Nội</td>
                      </tr>
                      <tr>
                        <td class="item-text-infor">
                          <img
                            src="img/candidate-time-icon.svg"
                            class="candidate-infor-job-icon"
                          />
                          Cập nhật :
                        </td>
                        <td class="item-text-value">17/07/2020</td>
                      </tr>
                    </table>
                  </div>
                </div>
              </div>
              <div class="candidate-item">
                <div class="candidate-avatar">
                  <img class="avatar-img" src="img/business-woman.svg" />
                </div>
                <div class="candidate-infor">
                  <div class="candidate-name">
                    <span class="candidate-name-value">Lê Thị Huyền</span>
                    <span class="candidate-job-title">Nhân viên bán hàng</span>
                  </div>
                  <div class="candidate-info-tbl-wrapper">
                    <table class="candidate-info-tbl">
                      <tr>
                        <td class="item-text-infor">
                          <img
                            src="img/salary-icon.svg"
                            class="candidate-infor-job-icon"
                          />
                          Mức lương :
                        </td>
                        <td class="item-text-value">7,000,000 đ</td>
                      </tr>
                      <tr>
                        <td class="item-text-infor">
                          <img
                            src="img/candidate-phone-icon.svg"
                            class="candidate-infor-job-icon"
                          />
                          Số điện thoại :
                        </td>
                        <td class="item-text-value infor-limit">
                          037 3498 0xx
                        </td>
                      </tr>
                      <tr>
                        <td class="item-text-infor">
                          <img
                            src="img/candidate-location-icon.svg"
                            class="candidate-infor-job-icon"
                          />
                          Địa chỉ :
                        </td>
                        <td class="item-text-value">Hà Nội</td>
                      </tr>
                      <tr>
                        <td class="item-text-infor">
                          <img
                            src="img/candidate-time-icon.svg"
                            class="candidate-infor-job-icon"
                          />
                          Cập nhật :
                        </td>
                        <td class="item-text-value">17/07/2020</td>
                      </tr>
                    </table>
                  </div>
                </div>
              </div>
              <div class="candidate-item">
                <div class="candidate-avatar">
                  <img class="avatar-img" src="img/business-man.svg" />
                </div>
                <div class="candidate-infor">
                  <div class="candidate-name">
                    <span class="candidate-name-value">Phan Văn Thành</span>
                    <span class="candidate-job-title"
                      >Nhân viên hành chính văn phòng</span
                    >
                  </div>
                  <div class="candidate-info-tbl-wrapper">
                    <table class="candidate-info-tbl">
                      <tr>
                        <td class="item-text-infor">
                          <img
                            src="img/salary-icon.svg"
                            class="candidate-infor-job-icon"
                          />
                          Mức lương :
                        </td>
                        <td class="item-text-value">Thỏa thuận</td>
                      </tr>
                      <tr>
                        <td class="item-text-infor">
                          <img
                            src="img/candidate-phone-icon.svg"
                            class="candidate-infor-job-icon"
                          />
                          Số điện thoại :
                        </td>
                        <td class="item-text-value infor-limit">
                          037 3498 0xx
                        </td>
                      </tr>
                      <tr>
                        <td class="item-text-infor">
                          <img
                            src="img/candidate-location-icon.svg"
                            class="candidate-infor-job-icon"
                          />
                          Địa chỉ :
                        </td>
                        <td class="item-text-value">Hà Nội</td>
                      </tr>
                      <tr>
                        <td class="item-text-infor">
                          <img
                            src="img/candidate-time-icon.svg"
                            class="candidate-infor-job-icon"
                          />
                          Cập nhật :
                        </td>
                        <td class="item-text-value">17/07/2020</td>
                      </tr>
                    </table>
                  </div>
                </div>
              </div>
              <div class="candidate-item">
                <div class="candidate-avatar">
                  <img class="avatar-img" src="img/business-woman.svg" />
                </div>
                <div class="candidate-infor">
                  <div class="candidate-name">
                    <span class="candidate-name-value">Lê Thị Huyền</span>
                    <span class="candidate-job-title">Nhân viên bán hàng</span>
                  </div>
                  <div class="candidate-info-tbl-wrapper">
                    <table class="candidate-info-tbl">
                      <tr>
                        <td class="item-text-infor">
                          <img
                            src="img/salary-icon.svg"
                            class="candidate-infor-job-icon"
                          />
                          Mức lương :
                        </td>
                        <td class="item-text-value">7,000,000 đ</td>
                      </tr>
                      <tr>
                        <td class="item-text-infor">
                          <img
                            src="img/candidate-phone-icon.svg"
                            class="candidate-infor-job-icon"
                          />
                          Số điện thoại :
                        </td>
                        <td class="item-text-value infor-limit">
                          037 3498 0xx
                        </td>
                      </tr>
                      <tr>
                        <td class="item-text-infor">
                          <img
                            src="img/candidate-location-icon.svg"
                            class="candidate-infor-job-icon"
                          />
                          Địa chỉ :
                        </td>
                        <td class="item-text-value">Hà Nội</td>
                      </tr>
                      <tr>
                        <td class="item-text-infor">
                          <img
                            src="img/candidate-time-icon.svg"
                            class="candidate-infor-job-icon"
                          />
                          Cập nhật :
                        </td>
                        <td class="item-text-value">17/07/2020</td>
                      </tr>
                    </table>
                  </div>
                </div>
              </div>
              <div class="candidate-item">
                <div class="candidate-avatar">
                  <img class="avatar-img" src="img/business-man.svg" />
                </div>
                <div class="candidate-infor">
                  <div class="candidate-name">
                    <span class="candidate-name-value">Phan Văn Thành</span>
                    <span class="candidate-job-title"
                      >Nhân viên hành chính văn phòng</span
                    >
                  </div>
                  <div class="candidate-info-tbl-wrapper">
                    <table class="candidate-info-tbl">
                      <tr>
                        <td class="item-text-infor">
                          <img
                            src="img/salary-icon.svg"
                            class="candidate-infor-job-icon"
                          />
                          Mức lương :
                        </td>
                        <td class="item-text-value">Thỏa thuận</td>
                      </tr>
                      <tr>
                        <td class="item-text-infor">
                          <img
                            src="img/candidate-phone-icon.svg"
                            class="candidate-infor-job-icon"
                          />
                          Số điện thoại :
                        </td>
                        <td class="item-text-value infor-limit">
                          037 3498 0xx
                        </td>
                      </tr>
                      <tr>
                        <td class="item-text-infor">
                          <img
                            src="img/candidate-location-icon.svg"
                            class="candidate-infor-job-icon"
                          />
                          Địa chỉ :
                        </td>
                        <td class="item-text-value">Hà Nội</td>
                      </tr>
                      <tr>
                        <td class="item-text-infor">
                          <img
                            src="img/candidate-time-icon.svg"
                            class="candidate-infor-job-icon"
                          />
                          Cập nhật :
                        </td>
                        <td class="item-text-value">17/07/2020</td>
                      </tr>
                    </table>
                  </div>
                </div>
              </div>
              <div class="candidate-item">
                <div class="candidate-avatar">
                  <img class="avatar-img" src="img/business-woman.svg" />
                </div>
                <div class="candidate-infor">
                  <div class="candidate-name">
                    <span class="candidate-name-value">Lê Thị Huyền</span>
                    <span class="candidate-job-title">Nhân viên bán hàng</span>
                  </div>
                  <div class="candidate-info-tbl-wrapper">
                    <table class="candidate-info-tbl">
                      <tr>
                        <td class="item-text-infor">
                          <img
                            src="img/salary-icon.svg"
                            class="candidate-infor-job-icon"
                          />
                          Mức lương :
                        </td>
                        <td class="item-text-value">7,000,000 đ</td>
                      </tr>
                      <tr>
                        <td class="item-text-infor">
                          <img
                            src="img/candidate-phone-icon.svg"
                            class="candidate-infor-job-icon"
                          />
                          Số điện thoại :
                        </td>
                        <td class="item-text-value infor-limit">
                          037 3498 0xx
                        </td>
                      </tr>
                      <tr>
                        <td class="item-text-infor">
                          <img
                            src="img/candidate-location-icon.svg"
                            class="candidate-infor-job-icon"
                          />
                          Địa chỉ :
                        </td>
                        <td class="item-text-value">Hà Nội</td>
                      </tr>
                      <tr>
                        <td class="item-text-infor">
                          <img
                            src="img/candidate-time-icon.svg"
                            class="candidate-infor-job-icon"
                          />
                          Cập nhật :
                        </td>
                        <td class="item-text-value">17/07/2020</td>
                      </tr>
                    </table>
                  </div>
                </div>
              </div>
              <div class="candidate-item">
                <div class="candidate-avatar">
                  <img class="avatar-img" src="img/business-man.svg" />
                </div>
                <div class="candidate-infor">
                  <div class="candidate-name">
                    <span class="candidate-name-value">Phan Văn Thành</span>
                    <span class="candidate-job-title"
                      >Nhân viên hành chính văn phòng</span
                    >
                  </div>
                  <div class="candidate-info-tbl-wrapper">
                    <table class="candidate-info-tbl">
                      <tr>
                        <td class="item-text-infor">
                          <img
                            src="img/salary-icon.svg"
                            class="candidate-infor-job-icon"
                          />
                          Mức lương :
                        </td>
                        <td class="item-text-value">Thỏa thuận</td>
                      </tr>
                      <tr>
                        <td class="item-text-infor">
                          <img
                            src="img/candidate-phone-icon.svg"
                            class="candidate-infor-job-icon"
                          />
                          Số điện thoại :
                        </td>
                        <td class="item-text-value infor-limit">
                          037 3498 0xx
                        </td>
                      </tr>
                      <tr>
                        <td class="item-text-infor">
                          <img
                            src="img/candidate-location-icon.svg"
                            class="candidate-infor-job-icon"
                          />
                          Địa chỉ :
                        </td>
                        <td class="item-text-value">Hà Nội</td>
                      </tr>
                      <tr>
                        <td class="item-text-infor">
                          <img
                            src="img/candidate-time-icon.svg"
                            class="candidate-infor-job-icon"
                          />
                          Cập nhật :
                        </td>
                        <td class="item-text-value">17/07/2020</td>
                      </tr>
                    </table>
                  </div>
                </div>
              </div>
              <div class="candidate-item">
                <div class="candidate-avatar">
                  <img class="avatar-img" src="img/business-woman.svg" />
                </div>
                <div class="candidate-infor">
                  <div class="candidate-name">
                    <span class="candidate-name-value">Lê Thị Huyền</span>
                    <span class="candidate-job-title">Nhân viên bán hàng</span>
                  </div>
                  <div class="candidate-info-tbl-wrapper">
                    <table class="candidate-info-tbl">
                      <tr>
                        <td class="item-text-infor">
                          <img
                            src="img/salary-icon.svg"
                            class="candidate-infor-job-icon"
                          />
                          Mức lương :
                        </td>
                        <td class="item-text-value">7,000,000 đ</td>
                      </tr>
                      <tr>
                        <td class="item-text-infor">
                          <img
                            src="img/candidate-phone-icon.svg"
                            class="candidate-infor-job-icon"
                          />
                          Số điện thoại :
                        </td>
                        <td class="item-text-value infor-limit">
                          037 3498 0xx
                        </td>
                      </tr>
                      <tr>
                        <td class="item-text-infor">
                          <img
                            src="img/candidate-location-icon.svg"
                            class="candidate-infor-job-icon"
                          />
                          Địa chỉ :
                        </td>
                        <td class="item-text-value">Hà Nội</td>
                      </tr>
                      <tr>
                        <td class="item-text-infor">
                          <img
                            src="img/candidate-time-icon.svg"
                            class="candidate-infor-job-icon"
                          />
                          Cập nhật :
                        </td>
                        <td class="item-text-value">17/07/2020</td>
                      </tr>
                    </table>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
      <div class="main-content-right">
        <div class="account-vip-note block-infor-background">
          <div class="account-vip-note-title block-infor-title">
            Quyền lợi gói Vip
          </div>
          <div class="account-vip-note-item-wrapper">
            <div class="account-vip-note-item">
              <div class="note-star">★</div>
              <p>Xem không giới hạn <br />tin ứng tuyển / ngày</p>
            </div>
            <div class="account-vip-note-item">
              <div class="note-star">★</div>
              <p>
                Hiển thị đầy đủ<br />
                thông tin ứng viên
              </p>
            </div>
          </div>
          <div class="account-vip-note-action">
            <button type="button" class="btn-register" @click="submitRegister">ĐĂNG KÝ NGAY</button>
          </div>
        </div>
      </div>
    </div>
  </section>
</template>
<script>
import SearchFilter from "../components/share/SearchFilter.vue";
export default {
  components: { SearchFilter },
  layout: "default",
  methods: {
    submitRegister() {
      this.$router.push('/register');
    }
  },
  created() {},
  mounted() {}
};
</script>
<style scoped>
.page-content-wrapper {
  border-bottom: 3px solid var(--primary-color);
  padding-bottom: 40px;
}
.top-content-wrapper {
  min-height: 400px;
  padding: 0 !important;
  background: linear-gradient(
      hsla(137.8, 100%, 94.7%, 0.3),
      hsla(0, 0%, 20.8%, 0.06)
    ),
    url("../static/img/banner-home-1.png");
  background-size: cover;
  background-repeat: no-repeat;
  background-position: 50% 50%;
  padding-top: 70px !important;
}
.top-content {
  padding: 5px 0;
  background: #00000073;
  border-radius: 4px;
}
.top-title {
  padding: 15px 20px 0 20px;
  color: var(--primary-color);
}
.block-title {
  font-size: 1.2rem;
  font-weight: 600;
  color: var(--primary-color);
}
.top-title__secondary {
  margin-top: 5px;
  font-size: 0.95em;
  color: #e3e3e3;
}
.main-content {
  display: flex;
  margin-top: 30px;
}
.main-content-left {
  width: 700px;
}
.main-content-right {
  margin-left: 50px;
  min-width: 250px;
}
.introduce-content {
  display: flex;
  position: relative;
  margin-left: -10px;
  margin-right: -10px;
  margin-top: 6px;
}
.introduce-content-text {
  font-size: 0.9em;
  margin-top: 7px;
  color: #6a6a6a;
  line-height: 1.4;
}
.introduce-item {
  margin: 5px;
  padding: 5px;
  width: 33.33%;
  min-height: 270px;
  background: #fff;
}
.introduce-item .content-title {
  margin-top: 6px;
  font-weight: 500;
  font-size: 1.1em;
  text-align: center;
  color: var(--primary-color);
}
.introduce-img-item {
  width: 100%;
  height: auto;
  border-radius: 5px;
}
.scan-rate {
  background: rgba(0, 0, 0, 0.6);
  border-radius: 6px;
  margin-top: 38px;
}
.block-infor-background {
  background: #ffcf9b3d;
}
.scan-rate-items > .scan-rate-item:not(:first-child) {
  margin-left: 30px;
  position: relative;
}
.scan-rate-items > .scan-rate-item:not(:first-child):after {
  content: "";
  position: absolute;
  left: -15px;
  top: 0;
  height: 100%;
  width: 1px;
  background: #ffbfbf;
}
.scan-rate-title {
  text-align: center;
  color: #fff;
  background: var(--primary-color);
  font-size: 1.2rem;
}
.scan-rate-content {
  padding: 20px 15px;
}
.scan-rate-time {
  font-size: .85em;
  color: #989898;
  text-align: center;
  margin-top: 10px;
}
.scan-rate-items {
  display: flex;
}
.scan-rate-item__value {
  text-align: center;
  color: var(--primary-color);
  font-size: 1.5rem;
  font-weight: 600;
}
.scan-rate-item__title {
  margin-top: 2px;
  font-size: 0.95em;
  color: #939393;
}
.account-vip-note {
  margin-top: 40px;
  border-radius: 6px;
  padding-bottom: 13px;
}
.account-vip-note-title {
  text-align: center;
  font-size: 0.85em;
  font-size: 1.2rem;
  color: #fff;
}
.account-vip-note-item-wrapper {
  margin-top: 15px;
  padding: 0 15px;
}
.account-vip-note-item {
  line-height: 1.4;
  font-size: 0.9em;
  color: var(--text-thin-color);
  display: flex;
  align-items: baseline;
}
.account-vip-note-item-wrapper > .account-vip-note-item:not(:first-child) {
  margin-top: 10px;
}
.note-star {
  width: 16px;
  height: 16px;
  display: inline-flex;
  justify-content: center;
  align-items: center;
  background: var(--primary-color);
  color: #fff;
  border-radius: 100%;
  font-size: 0.8em;
  border: 1px solid #ff5e00;
  box-shadow: 1px 1px 3px #ff9152;
  margin-right: 15px;
}
.block-infor-title {
  padding: 11px 15px;
  background: var(--primary-color);
  border-top-left-radius: 5px;
  border-top-right-radius: 5px;
  line-height: 1;
}
.account-vip-note-action {
  margin-top: 12px;
  margin: 12px 15px 10px;
}
.btn-register {
  background: var(--primary-color);
  background: linear-gradient(to right, #db5959, #f89700);
  width: 100%;
  padding: 10px 12px;
  line-height: 1;
  font-size: 1em;
  letter-spacing: 0.05em;
  color: #fff;
  font-weight: 500;
  border-radius: 20px;
  text-align: center;
}
.candidate-item-wrapper {
  margin-top: 20px;
}
.candidate-item-wrapper > .candidate-item:not(:first-child) {
  margin-top: 15px;
}
.candidate-item {
  display: flex;
  background: #f6f6f6;
  border: 1px solid #dbd9d9;
  border-radius: 5px;
}
.candidate-item {
  display: flex;
  width: 100%;
}
.candidate-avatar {
  width: 130px;
  padding: 10px;
  border-top-left-radius: 5px;
  border-bottom-left-radius: 5px;
}
.avatar-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}
.candidate-infor {
  flex-grow: 1;
  padding: 10px;
  border-top-right-radius: 5px;
  border-bottom-right-radius: 5px;
}
.candidate-infor > div:not(:first-child) {
  margin-top: 7px;
}
.candidate-job-title {
  font-size: 0.75rem;
  font-weight: 600;
  letter-spacing: 0.04em;
  color: #455a64;
  padding: 2px 4px;
  background: #f1f1f1;
  border-radius: 30px;
}
.candidate-infor-job-icon {
  width: 13px;
  margin-right: 5px;
}
.candidate-name {
  font-size: 1.2em;
  letter-spacing: 0.03em;
  color: #3d3d3d;
  display: flex;
  flex-wrap: wrap;
  align-items: center;
}
.candidate-name-value {
  margin-right: 5px;
}
.item-text-infor {
  font-size: 0.9em;
  color: #455a64;
}
.item-text-value {
  color: var(--primary-color);
  font-size: 0.9em;
  font-weight: 600;
}
.candidate-info-tbl-wrapper {
  margin-top: 0 !important;
}
.candidate-info-tbl {
  margin-top: 2px;
}
.candidate-info-tbl tr td {
  padding: 2px 5px;
}
.candidate-info-tbl tr td:nth-child(1) {
  padding-left: 0;
}
.infor-limit {
  color: #7f7c7c;
}
@media (max-width: 1023px) {
  .main-content, .introduce-content {
    flex-direction: column-reverse;
  }
  .top-content {
    background: unset;
  }
  .scan-rate-items {
    justify-content: center;
  }
  .main-content-left {
    width: unset;
  }
  .main-content-right {
    margin-left: 0;
    margin-bottom: 20px;
  }
  .introduce-item {
    width: 100%;
  }
}

@media(max-width:1023px) {
  .content-left-filter, .content-right-filter{
    width: 100%;
  }
  .content-left-filter {
    position: relative;
    min-height: unset;
    flex-direction: row;
    top: 0;
  }
  .left-filter-block {
    width: 50%;
    padding-right: 15px;
    background: #ebebeb;
    padding: 10px;
  }
  .account-vip-note {
    flex-grow: 1;
    margin-left: 15px;
    border: 1px dotted var(--primary-color);
    padding: 10px;
    margin-left: 0;
  }
  .candidate-item-wrapper {
    margin-left: 0;
    margin-top: 20px;
  }
  .main-content {
    align-items: normal;
  }
  .left-filter-block {
    display: none;
  }
  .candidate-avatar {
    display: none;
  }
}
</style>
