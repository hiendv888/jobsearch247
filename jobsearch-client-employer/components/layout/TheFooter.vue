<template>
  <section class="footer-wrapper">
    <div class="footer-content">
      <div class="company-infor-block">
        <div
          class="logo"
          style="font-size:1.2em; transform: scale(.7); margin-left:-18%;"
        >
          <span
            class="job-logo"
            style="color: var(--primary-color); font-weight: 500; letter-spacing: -.5px;
                    font-size: 1.5em; border: 2px solid var(--primary-color); padding: 2px 5px;"
            >Job</span
          >
          Search
        </div>
        <div class="company-name">
          Công ty Cổ phần Viễn thông Tuổi Trẻ - Yotel Corp
        </div>
        <div class="company-info">
          <p class="info-title">Địa chỉ tên miền : http://job-search.vn</p>
          <p>
            Trụ sở : Tầng 6A, tháp B, tòa nhà Central Point,<br />
            219 Trung Kính, Phường Yên Hòa, Cầu Giấy, Hà Nội
          </p>
          <p>ĐKKD Số: xxxxxxxxxxx cấp ngày 13/07/2020</p>
        </div>
        <div class="descreption">
          Job-search.vn tổng hợp tin ứng tuyển bởi chương trình máy tính
          <br />Chúng tôi không sở hữu các thông tin này
        </div>
      </div>
      <div class="customer-caring">
        <CustomerCaring />
      </div>
    </div>
  </section>
</template>
<script>
import CustomerCaring from '../layout/TheCustomerCaring';
export default {
  components: {CustomerCaring},
  data() {
    return {};
  },
  methods: {},
  created() {},
  mounted() {},
  watch: {}
};
</script>
<style scoped>
.footer-wrapper {
  padding: 35px;
}
.footer-content {
  display: flex;
  margin-left: auto;
  justify-content: center;
  flex-wrap: wrap;
}
.company-name {
  font-size: .85em;
  font-weight: 600;
  margin-top: 5px;
}
.company-info {
  font-size: .87em;
  line-height: 1.5;
  margin-top: 5px;
}
.descreption {
  margin-top: 10px;
  font-size: .8em;
  line-height: 1.5;
  color: var(--text-thin-color);
}
.customer-caring {
  margin-left: 150px;
}
@media (max-width: 1024px) {
  .customer-caring {
      margin-left: 0;
      margin-top: 20px;
  }
  .footer-content {
      justify-content: flex-start;
  }
}
@media (max-width: 768px) {
  .customer-caring {
    display: none;
  }
  .footer-wrapper {
    padding: 15px 20px;
  }
  .descreption {
    display: none;
  }
}
@media(max-width: 520px) {
  .company-info {
    line-height: 1.4;
    font-size: .8em;
  }
  .descreption {
    margin-top: 0;
  }
}
</style>
