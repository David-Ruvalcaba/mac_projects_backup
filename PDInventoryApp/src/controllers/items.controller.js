const getItems = (req,res) => {
    // this is the placeholder response until I have the postgres table
    res.json(
        [{id: 1, concentration: "2.5%", quantity: 2}]
    );
};

const postItems = (req, res) => {
    const item = req.body;
    // this is the placeholder save and response until I have the postgres table
    res.status(201).json(
        {status: "Item added", item}
    );
};

module.exports = {
    getItems,
    postItems
}