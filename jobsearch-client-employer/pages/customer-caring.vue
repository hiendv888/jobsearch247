<template>
  <section class="page-content page-background">
    <div class="block-wrapper">
      <div class="customer-caring-wrapper content-shadow">
        <CustomerCaring />
      </div>
    </div>
  </section>
</template>
<script>
import CustomerCaring from "../components/layout/TheCustomerCaring";
export default {
  components: {
    CustomerCaring
  },
  layout: "default",
  created() {}
};
</script>
<style scoped>
.customer-caring-wrapper {
  padding: 30px 20px;
  background: #fff;
  border-radius: 4px;
}
@media(max-width: 768px) {
  .page-content {
    padding-bottom: 90px;
  }
  .page-content .block-wrapper{
    width: 100%;
  }
}
</style>
