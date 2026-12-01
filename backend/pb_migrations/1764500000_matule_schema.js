/// <reference path="../pb_data/types.d.ts" />
// Схема Matule для Pocketbase v0.23+. Применяется автоматически при запуске `./pocketbase serve`.
migrate((app) => {
  const own = "@request.auth.id != '' && user = @request.auth.id";
  const createOwn = "@request.auth.id != '' && @request.body.user = @request.auth.id";

  // users: дополнительные поля профиля
  const users = app.findCollectionByNameOrId("users");
  users.fields.add(new TextField({ name: "firstname" }));
  users.fields.add(new TextField({ name: "lastname" }));
  users.fields.add(new TextField({ name: "patronymic" }));
  users.fields.add(new DateField({ name: "birthday" }));
  users.fields.add(new SelectField({ name: "gender", maxSelect: 1, values: ["male", "female"] }));
  app.save(users);

  // news: акции и новости (публичное чтение)
  app.save(new Collection({
    type: "base",
    name: "news",
    listRule: "",
    viewRule: "",
    fields: [
      { type: "text", name: "title", required: true },
      { type: "number", name: "price" },
      { type: "file", name: "image", maxSelect: 1, maxSize: 5242880, mimeTypes: ["image/png", "image/jpeg", "image/webp"] },
      { type: "autodate", name: "created", onCreate: true },
    ],
  }));

  // products: каталог описаний (публичное чтение)
  app.save(new Collection({
    type: "base",
    name: "products",
    listRule: "",
    viewRule: "",
    fields: [
      { type: "text", name: "title", required: true },
      { type: "editor", name: "description" },
      { type: "number", name: "price", required: true },
      { type: "text", name: "type" },
      { type: "select", name: "category", maxSelect: 1, values: ["Женщинам", "Мужчинам", "Детям", "Аксессуары"] },
      { type: "text", name: "approximate_cost" },
      { type: "autodate", name: "created", onCreate: true },
    ],
  }));
  const products = app.findCollectionByNameOrId("products");

  // cart: корзина, доступна только владельцу
  app.save(new Collection({
    type: "base",
    name: "cart",
    listRule: own, viewRule: own, createRule: createOwn, updateRule: own, deleteRule: own,
    fields: [
      { type: "relation", name: "user", required: true, maxSelect: 1, collectionId: users.id, cascadeDelete: true },
      { type: "relation", name: "product", required: true, maxSelect: 1, collectionId: products.id, cascadeDelete: true },
      { type: "number", name: "count", required: true, min: 1, onlyInt: true },
      { type: "autodate", name: "created", onCreate: true },
    ],
  }));

  // orders: заказы, создаются и читаются владельцем
  app.save(new Collection({
    type: "base",
    name: "orders",
    listRule: own, viewRule: own, createRule: createOwn,
    fields: [
      { type: "relation", name: "user", required: true, maxSelect: 1, collectionId: users.id, cascadeDelete: true },
      { type: "json", name: "items", required: true },
      { type: "number", name: "total" },
      { type: "autodate", name: "created", onCreate: true },
    ],
  }));

  // projects: проекты пользователя
  app.save(new Collection({
    type: "base",
    name: "projects",
    listRule: own, viewRule: own, createRule: createOwn, updateRule: own, deleteRule: own,
    fields: [
      { type: "relation", name: "user", required: true, maxSelect: 1, collectionId: users.id, cascadeDelete: true },
      { type: "text", name: "title", required: true },
      { type: "text", name: "type", required: true },
      { type: "date", name: "date_start", required: true },
      { type: "date", name: "date_end", required: true },
      { type: "text", name: "recipient", required: true },
      { type: "text", name: "description_source", required: true },
      { type: "text", name: "category", required: true },
      { type: "file", name: "image", maxSelect: 1, maxSize: 10485760, mimeTypes: ["image/png", "image/jpeg", "image/webp"] },
      { type: "autodate", name: "created", onCreate: true },
    ],
  }));
}, (app) => {
  for (const name of ["projects", "orders", "cart", "products", "news"]) {
    app.delete(app.findCollectionByNameOrId(name));
  }
  const users = app.findCollectionByNameOrId("users");
  for (const f of ["firstname", "lastname", "patronymic", "birthday", "gender"]) users.fields.removeByName(f);
  app.save(users);
});
