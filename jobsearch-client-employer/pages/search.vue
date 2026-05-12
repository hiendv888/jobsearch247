<template>
  <section class="page-content search-component">
    <SearchFilter :isShadow="true" class="search-filter-wrapper"></SearchFilter>
    <div class="block-wrapper main-content-wrapper">
      <div class="main-content">
        <div class="content-left-filter">
          <div class="left-filter-block">
            <div class="province-block">
              <div class="block-title">KHU VỰC</div>
              <div class="left-filter-content">
                <div class="left-filter-item checkbox-custom">
                  <input
                    class="checkbox-input-custom"
                    name="checkbox-province"
                    type="radio"
                    id="province-hn"
                    checked
                  />
                  <label class="checkbox-label-custom" for="province-hn"
                    >Hà Nội</label
                  >
                </div>
                <div class="left-filter-item checkbox-custom">
                  <input
                    class="checkbox-input-custom"
                    name="checkbox-province"
                    type="radio"
                    id="province-dn"
                  />
                  <label class="checkbox-label-custom" for="province-dn"
                    >Đà Nẵng</label
                  >
                </div>
                <div class="left-filter-item checkbox-custom">
                  <input
                    class="checkbox-input-custom"
                    name="checkbox-province"
                    type="radio"
                    id="province-hcm"
                  />
                  <label class="checkbox-label-custom" for="province-hcm"
                    >TP. Hồ Chí Minh</label
                  >
                </div>
              </div>
            </div>
            <hr class="hr-block" />
            <div class="distric-block">
              <div class="block-title">QUẬN / HUYỆN</div>
              <div class="choice-district-wrapper position-relative">
                <Choice ref="choiceDistrict" :options="choiceDistrict.options">
                  <select id="select-district"></select>
                </Choice>
              </div>
            </div>
          </div>
          <div class="account-vip-note">
            <div class="account-vip-note-title">
              <div class="note-star" style="margin-left: 5px;">★</div>
              Quyền lợi gói Vip
              <div class="note-star" style="margin-right: 5px;">★</div>
            </div>
            <div class="account-vip-note-item-wrapper">
              <p class="account-vip-note-item">
                + Xem không giới hạn tin ứng tuyển / ngày
              </p>
              <p class="account-vip-note-item">
                + Hiển thị đầy đủ thông tin ứng viên
              </p>
            </div>
            <div class="account-vip-note-action">
              <button
                type="button"
                class="btn-register"
                @click="submitRegister"
              >
                ĐĂNG KÝ NGAY
              </button>
            </div>
          </div>
        </div>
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
                    <td class="item-text-value infor-limit">037 3498 0xx</td>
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
                    <td class="item-text-value infor-limit">037 3498 0xx</td>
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
                    <td class="item-text-value infor-limit">037 3498 0xx</td>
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
                    <td class="item-text-value infor-limit">037 3498 0xx</td>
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
                    <td class="item-text-value infor-limit">037 3498 0xx</td>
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
                    <td class="item-text-value infor-limit">037 3498 0xx</td>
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
                    <td class="item-text-value infor-limit">037 3498 0xx</td>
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
                    <td class="item-text-value infor-limit">037 3498 0xx</td>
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
                    <td class="item-text-value infor-limit">037 3498 0xx</td>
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
                    <td class="item-text-value infor-limit">037 3498 0xx</td>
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
  </section>
</template>
<script>
import { CHOICE_DISTRICT_PLACEHOLDER_TEXT } from "../plugins/constant";
import SearchFilter from "../components/share/SearchFilter";
import Choice from "../components/base/BaseChoice";

export default {
  components: { SearchFilter, Choice },
  layout: "default",
  data: function() {
    return {
      choiceDistrict: {
        options: {
          choices: [
            { value: "1", label: "Quận 1" },
            { value: "2", label: "Quận 2" },
            { value: "3", label: "Quận 3" },
            { value: "4", label: "Quận 4" },
            { value: "5", label: "Quận 5" }
          ],
          // selectedValue: that.$route.query[QUERY_PARAM_JOB_VALUE],
          searchPlaceholderValue: CHOICE_DISTRICT_PLACEHOLDER_TEXT
        }
      }
    };
  },
  methods: {
    submitRegister() {
      this.$router.push("/register");
    }
  },
  mounted() {}
};
</script>
<style>
/* .search-component .location-icon {
  height: 16px;
  margin-right: 10px;
}
.search-component .choices__input {
  padding-left: 15px!important;
}
.search-component .choices__item.choices__item--selectable {
  display: flex;
  align-items: flex-end;
  line-height: 1;
}
.search-component .choices__list.choices__list--dropdown {
  transform: scale(.9);
  opacity: 0;
  transition: all ease-out .15s;
}
.search-component .choices__list.choices__list--dropdown.is-active {
  transform: scale(1);
  opacity: 1;
}
.search-component .choices__inner {
  padding-bottom: 4px !important;
  min-height: 40px;
  background: #fff;
}
.search-component .search-top-bar-wrapper .choices__inner {
  border: none;
  border-radius: 0;
  transition: all .2s;
}
.search-component .choices__item.choices__item--choice {
  line-height: 1.4;
} */

/* .search-component .choices__list .choices__item.choices__item--choice {
  border-bottom: 1px solid #f0f0f0;
  padding: 11px 15px;
  color: var(--text-main-color);
  font-size: 0.9em;
  word-break: break-word;
}
.search-component .choices__list--dropdown {
  box-shadow: 5px 10px 20px 0 rgba(34, 36, 38, 0.2),
  -5px 10px 20px 0 rgba(34, 36, 38, 0.2);
  margin-top: 6px;
  border-radius: 3px;
  border: 1px solid #d4d4d5;
} */
</style>
<style scoped>
/* .search-top-bar-wrapper {
  padding-top: 20px;
  padding-bottom: 20px;
  margin-top: -40px;
}
.search-top-bar {
  background: #fff;
  padding: 4px;
  box-shadow: 1px 2px 6px #e5e5e5, -1px -2px 6px #e5e5e5;
  border-radius: 5px;
}
.input-search {
  width: 100%;
  height: 40px;
  padding: 0 15px 0 37px;
  line-height: 1;
  font-size: 0.95em;
  transition: none;
}
.input-search:focus {
  border: none;
}
.input-search-wrapper::before {
  content: "";
  position: absolute;
  top: 50%;
  left: 12px;
  width: 16px;
  height: 30px;
  transform: translateY(-50%);
  background-image: url("../static/img/search-icon.svg");
  background-size: 100% 100%;
}
.input-search-wrapper {
  width: 32.4%;
  position: relative;
}
.select-job-wrapper {
  width: 39.6%;
  position: relative;
}
.select-salary-wrapper {
  width: 28%;
}
.select-job-wrapper:after, .input-search-wrapper:after {
  content: '';
  position: absolute;
  right: 0;
  top: 25%;
  width: 1px;
  height: 50%;
  background: gray;
  background: #d8d8d8;
} */
.search-filter-wrapper {
  margin-top: -40px;
}
.main-content {
  display: flex;
  align-items: flex-start;
}
.block-title {
  font-size: 0.75em;
  font-weight: 600;
}
.left-filter-content {
  margin-top: 10px;
  font-size: 0.9em;
}
.content-left-filter {
  width: 30%;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
  min-height: 450px;
  min-height: calc(100vh - 170px);
  background: #fff;
  padding: 15px;
  box-shadow: 1px 2px 6px #e0e0e0;
  border-radius: 5px;
  position: sticky;
  top: 20px;
}
.hr-block {
  margin-top: 15px;
  margin-bottom: 15px;
  border: 0;
  border-top: 1px solid rgba(0, 0, 0, 0.1);
}
.choice-district-wrapper {
  margin-top: 15px;
  border: 1px solid var(--primary-color);
  border-radius: 4px;
}
.account-vip-note-title {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  text-transform: uppercase;
  font-size: 0.85em;
  font-weight: 600;
  color: var(--primary-color);
}
.account-vip-note-item-wrapper {
  margin-top: 10px;
}
.account-vip-note-item {
  line-height: 1.7;
  font-size: 0.9em;
  color: var(--text-thin-color);
}
.note-star {
  width: 18px;
  height: 18px;
  line-height: 1;
  display: inline-flex;
  justify-content: center;
  align-items: center;
  background: var(--primary-color);
  color: #fff;
  border-radius: 100%;
  font-size: 0.8em;
  border: 1px solid #ff5e00;
  box-shadow: 1px 1px 3px #ff9152;
}
.account-vip-note-action {
  margin-top: 12px;
}
.btn-register {
  background: var(--primary-color);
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
  margin-left: 25px;
  flex-grow: 1;
}
.candidate-item-wrapper > .candidate-item:not(:first-child) {
  margin-top: 15px;
}
.candidate-item {
  display: flex;
  box-shadow: 1px 2px 6px #eee;
  box-shadow: 1px 2px 6px #e0e0e0;
  border-radius: 5px;
}
.candidate-item {
  display: flex;
  width: 100%;
}
.candidate-avatar {
  width: 130px;
  padding: 10px;
  background: #fff;
  border-top-left-radius: 5px;
  border-bottom-left-radius: 5px;
}
.avatar-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}
.candidate-infor {
  background: #fff;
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

@media (min-width: 1024px) {
  .account-vip-note {
    margin-top: 50px;
  }
}
@media (max-width: 1023px) {
  .main-content {
    flex-direction: column;
  }
  .content-left-filter,
  .content-right-filter {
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
