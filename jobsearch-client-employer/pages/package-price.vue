<template>
  <section class="page-content page-background">
    <div class="block-wrapper">
      <div class="page-title-wrapper">
        <span class="page-title">BẢNG GIÁ GÓI VIP THEO THÁNG</span>
      </div>
      <div class="page-content-wrapper">
        <div class="page-price content-shadow">
          <PackagePrice></PackagePrice>
        </div>
        <div class="descreption-block background-secondary">
          <p>Vui lòng liên hệ với bộ phận</p>
          <nuxt-link to="/customer-caring"><p class="primary-color">TƯ VẤN & KINH DOANH</p></nuxt-link>
          <p>để được tư vấn đầy đủ hơn</p>
        </div>
      </div>
    </div>
  </section>
</template>
<script>
import PackagePrice from "../components/share/PackagePrice.vue";
export default {
  components: {
    PackagePrice
  },
  layout: "default",
  created() {}
};
</script>
<style scoped>
.page-title-wrapper {
  position: relative;
  margin-bottom: 50px;
}
.page-title-wrapper:before {
  content: "";
  position: absolute;
  height: 100%;
  width: 3px;
  background: var(--primary-color);
}
.page-title {
  padding-left: 10px;
  font-weight: 600;
  font-size: 0.9em;
}
.page-content-wrapper {
  padding-top: 15px;
  margin-left: auto;
  margin-right: auto;
  display: flex;
  justify-content: center;
  flex-direction: row;
}
.block-wrapper {
  max-width: 1124px;
}
.descreption-block {
  margin-left: 30px;
  margin-top: 53px;
  color: #fff;
  border-radius: 4px;
  padding: 0 15px;
  font-size: 0.85em;
  display: inline-flex;
  height: 120px;
  line-height: 1.7;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  white-space: nowrap;
}
.part-name {
  font-size: 0.85rem;
  font-weight: 600;
}
@media (min-width: 1024px) {
  .block-wrapper {
    padding-bottom: 50px;
  }
}
@media (max-width: 1024px) {
  .page-title-wrapper {
    margin-bottom: 0;
  }
  .page-content-wrapper {
    flex-direction: column;
  }
  .descreption-block {
    margin-left: 0;
    margin-top: 20px;
  }
}
</style>
