<template>
  <section>
    <section class="home-page top-nav-section" :style="wrapperCss">
      <div class="top-menu top-align menu-on-desktop">
        <div class="logo" style="font-size:1.2em;">
          <span
            class="job-logo"
            style="color: var(--primary-color); font-weight: 500; letter-spacing: -.5px;
                        font-size: 1.5em; border: 2px solid var(--primary-color); padding: 2px 5px;"
            >Job</span
          >
          Search
        </div>
        <div class="top-nav-wrapper">
          <div class="top-nav active">
            <nuxt-link :to="homePageItem.to">{{ homePageItem.text }}</nuxt-link>
          </div>
          <div
            class="top-nav"
            v-for="item in itemsNotHomePage"
            :key="item.text"
          >
            <nuxt-link :to="item.to">{{ item.text }}</nuxt-link>
          </div>
        </div>
      </div>
        <MenuMobile class="menu-on-mobile" />
      <div class="top-content top-align">
        <h2>
          <span class="title-top-content"
            >NHẬN ỨNG VIÊN LIỀN TAY,<br />
            TUYỂN DỤNG ĐƯỢC NGAY</span
          >
        </h2>
        <br />
        <span class="top-content"
          >Hãy để <span class="top-title-page">JOBSEARCH.VN</span> đồng hành
          <br class="only-on-mobile">trên chặng đường tuyển dụng của bạn</span
        >
      </div>
      <div class="scroll-down" @click="scrollToContent">
        <span></span>
        Scroll
      </div>
    </section>
    <section class="container" id="$home-page-content">
      <div class="problem-block block-wrapper">
        <h2 class="block-title">
          80% DOANH NGHIỆP <br class="only-on-mobile">GẶP KHÓ KHĂN TRONG <br class="only-on-mobile">QUÁ TRÌNH TUYỂN DỤNG
        </h2>
        <div class="block-content problem-content">
          <div class="problem-item basic-item">
            <div class="content-title">Mất tiền ngay khi <br />đăng tin</div>
            <div class="content-text">
              Bạn sẽ mất tiền ngay khi đăng tin mà không cần biết hiệu quả tuyển
              dụng thế nào.
            </div>
          </div>
          <div class="problem-item basic-item">
            <div class="content-title">Mơ hồ về thông tin <br />ứng viên</div>
            <div class="content-text">
              Thông tin ứng viên mập mờ, thiếu tin cậy và không được cập nhật
              nhanh chóng.
            </div>
          </div>
          <div class="problem-item basic-item">
            <div class="content-title">
              Mất nhiều thời gian <br />sàng lọc hồ sơ
            </div>
            <div class="content-text">
              Tình trạng hồ sơ ứng viên đăng tải lên một cách tràn lan khiến nhà
              tuyển dụng khó tìm được người phù hợp.
            </div>
          </div>

          <div class="problem-item basic-item">
            <div class="content-title">
              Khó khăn trong việc <br />quản lý ứng viên
            </div>
            <div class="content-text">
              Không có tính năng hỗ trợ tìm kiếm danh sách ứng viên theo công
              việc gây khó khăn cho nhà tuyển dụng.
            </div>
          </div>
        </div>
      </div>
      <div class="block-background">
        <div class="satisfy-block block-wrapper">
          <h2 class="block-title basic-title">
            <span class="primary-color">JOBSEARCH.VN</span> - <br class="only-on-mobile">CÔNG CỤ LỌC TIN ỨNG TUYỂN <br class="only-on-mobile">HIỆU QUẢ
          </h2>
          <div class="block-content satisfy-content">
            <div class="satisfy-item basic-item">
              <img class="satisfy-img-item" src="img/intro_1.jpg" />
              <div class="content-title">
                +5,000 tin chính chủ/ngày <br />từ Facebook
              </div>
              <div class="content-text">
                100% tin từ facebook đã được xác thực, được lọc từ 2,000 groups
                FB và 2,000,000 comments.
              </div>
            </div>
            <div class="satisfy-item basic-item">
              <img class="satisfy-img-item" src="img/intro_2.jpg" />
              <div class="content-title">
                Nguồn ứng viên mới nhất tại thời điểm hiện tại
              </div>
              <div class="content-text">
                Nguồn facebook, nhu cầu ứng tuyển luôn được cập nhật theo thời
                gian để đảm bảo độ chính xác, kịp thời.
              </div>
            </div>
            <div class="satisfy-item basic-item">
              <img class="satisfy-img-item" src="img/intro_3.jpg" />
              <div class="content-title">
                Thành viên VIP chỉ từ <br />60,000 đ/tháng
              </div>
              <div class="content-text">
                Xem không giới hạn tin ứng tuyển, được sử dụng đầy đủ chức năng
                tìm kiếm.
              </div>
            </div>
          </div>
        </div>
        <div class="price-block block-wrapper">
          <h2 class="block-title basic-title">
            ĐĂNG KÝ NGAY HÔM NAY ĐỂ <br class="only-on-mobile">KHÔNG BỎ LỠ NHỮNG ỨNG VIÊN <br class="only-on-mobile">TIỀM NĂNG
          </h2>
          <div class="block-content price-content">
            <PackagePrice />
          </div>
        </div>
      </div>
    </section>
  </section>
</template>

<script>
import nav from "../components/layout/top_nav";
import PackagePrice from "../components/share/PackagePrice.vue";
import MenuMobile from "../components/layout/TheMenuMobile.vue";
export default {
  components: {
    PackagePrice,
    MenuMobile,
  },
  layout: 'empty',
  data() {
    let itemsOnDesktop = nav.items.filter(item => !item.isOnlyMobile);
    return {
      items: itemsOnDesktop,
      bgHomePageUrl: "",
      currPath: "/",
      wrapperCss: {
        "background-image": `url("${itemsOnDesktop[0].background}")`
      }
    };
  },
  methods: {
    scrollToContent() {
      this.$helper.smoothScroll("$home-page-content");
    }
  },
  computed: {
    itemsNotHomePage() {
      return this.items.slice(1, this.items.length);
    },
    homePageItem() {
      return this.items[0];
    }
  },
  created() {}
};
</script>

<style scoped>
.block-wrapper {
  max-width: 1176px;
}
.block-title {
  color: var(--text-main-color);
  text-align: center;
  font-size: 1.2rem;
  line-height: 1.5;
}
.block-content {
  display: flex;
  flex-wrap: wrap;
  justify-content: center;
  margin-top: 1.5rem;
}
.basic-title {
  position: relative;
}
.basic-title:after {
  content: "";
  position: absolute;
  bottom: -10px;
  left: 50%;
  transform: translateX(-50%);
  width: 10%;
  height: 2px;
  background: var(--primary-color);
}
.basic-item {
  box-shadow: 0px 0px 26px 4px #d3d3d396;
  border-radius: 8px;
}
.problem-item {
  margin: 20px;
  padding: 30px;
  width: calc(25% - 40px);
  min-width: 230px;
  min-height: 220px;
}
.content-title {
  font-weight: 600;
  font-weight: 500;
  font-size: 1.1em;
  text-align: center;
  color: var(--primary-color);
}
.content-text {
  font-size: 0.95em;
  margin-top: 15px;
  color: #6a6a6a;
  line-height: 1.4;
}
.block-background {
  background: #ececec;
  padding-top: 200px;
  margin-top: 250px;
  position: relative;
  padding-bottom: 50px;
}
.block-background::before {
  content: "";
  position: absolute;
  top: 0;
  left: 0;
  z-index: 0;
  width: 100%;
  height: 100px;
  background-image: url("../static/img/bg-ripple.svg");
  background-size: 100% 100%;
}
.satisfy-block {
  margin-top: -390px;
}
.satisfy-content {
  margin-top: 30px;
  border-radius: 8px;
  z-index: 999;
  position: relative;
}
.satisfy-item {
  margin: 20px;
  padding: 15px;
  width: calc(33.33% - 110px);
  min-width: 260px;
  min-height: 320px;
  background: #fff;
}
.satisfy-item .content-title {
  margin-top: 8px;
}
.satisfy-img-item {
  width: 100%;
  height: auto;
}
.price-block {
  margin-top: 50px;
}
.price-content .table-price-wrapper {
  box-shadow: 0px 0px 26px 4px #d3d3d396;
}
.price-block .block-title {
  margin-bottom: 80px;
}
.price-unit {
  color: #6a6a6a;
  font-size: .9em;
}

.top-nav-section {
  position: relative;
}
.menu-on-mobile {
    margin: 0 20px;
    background: var(--top-menu-bg);
  }
.top-nav-section > div:not(.menu-on-mobile) {
  font-size: .9em;

}
.top-nav-section.home-page {
  min-height: calc(100vh - 100px);
  background-position: 50% 50%;
  background-size: cover;
  background-repeat: no-repeat;
  padding-top: 25px;
}
.top-nav-section.home-page::before {
  position: absolute;
  bottom: 0;
  left: 0;
  content: "";
  width: 100%;
  height: 23%;
  background: -webkit-linear-gradient(
    top,
    rgba(0, 0, 0, 0) 0,
    rgba(0, 0, 0, 0.8) 80%,
    rgba(0, 0, 0, 0.8) 100%
  );
  background: linear-gradient(
    to bottom,
    rgba(0, 0, 0, 0) 0,
    rgba(0, 0, 0, 0.8) 80%,
    rgba(0, 0, 0, 0.8) 100%
  );
}
.top-nav-section.home-page .top-align {
  max-width: 70%;
}
.top-nav-section.home-page .top-menu {
  border-radius: 4px;
  box-shadow: 0 1px 5px 0 rgba(0, 0, 0, 0.1), 0 2px 2px 0 rgba(0, 0, 0, 0.1),
    0 3px 1px -2px rgba(0, 0, 0, 0.1);
  padding-left: 15px;
  padding-right: 15px;
}
.top-align {
  margin: 0 auto;
}
.top-menu {
  background: #fff;
  display: flex;
  height: 60px;
  align-items: center;
  justify-content: center;
}
.top-content {
  margin-top: calc(75vh - 230px);
  color: #fff;
}
.top-nav-wrapper {
  margin-left: auto;
  display: flex;
}
.top-nav-wrapper .top-nav:not(:last-child) {
  margin-right: 20px;
}
.top-nav a {
  color: var(--text-thin-color);
  transition: all 0.2s;
}
.top-nav.active a {
  color: var(--primary-color);
}
.title-top-content {
  font-weight: 600;
  font-size: 2rem;
  letter-spacing: 0.04em;
  line-height: 1.4;
}
.top-title-page {
  color: var(--primary-color);
}
.scroll-down {
  user-select: none;
  cursor: pointer;
  position: absolute;
  bottom: 25px;
  left: 50%;
  transform: translateX(-50%);
  color: #e5e5e5;
  font-size: 0.85em;
  letter-spacing: 1px;
}
.scroll-down:hover span {
  border-color: var(--primary-color);
}
.scroll-down span {
  position: absolute;
  top: -55px;
  left: 50%;
  width: 30px;
  height: 50px;
  margin-left: -15px;
  border: 1px solid #fff;
  border-radius: 50px;
  box-sizing: border-box;
  transition: all 0.25s;
}
.scroll-down span::before {
  position: absolute;
  top: 10px;
  left: 50%;
  content: "";
  width: 6px;
  height: 6px;
  margin-left: -3px;
  background-color: #fff;
  border-radius: 100%;
  -webkit-animation: snip-track 2s infinite;
  animation: snip-track 2s infinite;
  box-sizing: border-box;
}
@keyframes snip-track {
  0% {
    transform: translate(0, 0);
    opacity: 0;
  }
  40% {
    opacity: 1;
  }
  80% {
    transform: translate(0, 20px);
    opacity: 0;
  }
  100% {
    opacity: 0;
  }
}
@media(max-width: 768px) {
  .container {
    padding-top: 25px;
  }
  .top-nav-section.home-page {
    min-height: calc(100vh - 145px);
    padding-top: 20px;
  }
  .top-content {
    margin-top: calc(100vh - 480px);
  }
  .top-nav-section.home-page .top-align {
    max-width: 90%;
    text-align: center;
    background: #00000040;
    padding: 15px;
    border-radius: 3px;
  }
  .title-top-content {
    font-size: 1.35rem;
  }
  .problem-item, .satisfy-item {
    width: unset;
    min-height: 180px;
    margin: 10px;
    padding: 20px;
  }
  .price-block .block-title {
    margin-bottom: 40px;
  }
  .satisfy-content {
    margin-top: 25px!important;
  }
  .block-content {
    margin-top: .75rem;
  }
}
@media(min-width: 769px) {
  .only-on-mobile {
    display: none;
  }
}
@media(max-width: 1023px) {
  .menu-on-desktop {
    display: none;
  }
}
@media(min-width: 1024px) {
  .menu-on-mobile {
    display: none;
  }
}
</style>
