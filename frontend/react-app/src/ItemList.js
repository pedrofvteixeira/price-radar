import React, { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import axios from 'axios';
import './ItemList.css';

const ItemList = () => {
  const [items, setItems] = useState([]);

  useEffect(() => {
    console.log(process.env)
    axios.get(`${process.env.REACT_APP_BACKEND_SERVER}/api/v1/items`)
      .then(response => setItems(response.data))
      .catch(error => console.error('There was an error fetching the items:', error));
  }, []);

  const navigate = useNavigate();  

  const handleItemClick = (id) => {
      navigate(`/items/${id}`);
  };

  const getLatestDate = (prices) => {
    if (prices.length === 0) return "N/A";
    const latest = prices.sort((a, b) => b.id.created_at - a.id.created_at)[0];
    return new Date(latest.id.created_at * 1000).toLocaleDateString({}, {day: "2-digit", month: "short", year: "numeric", timeZone: "UTC"});
  };

  const getLatestPrice = (prices) => {
    if (prices.length === 0) return "N/A";
    const latest = prices.sort((a, b) => b.id.created_at - a.id.created_at)[0];
    return latest.price_in_eur;
  };

  return (
    <div>
      {items.map(item => (
        <div key={item.id} className="item" onClick={() => handleItemClick(item.id)}>
          <h3>{item.name}</h3>
          <div className="tags">
            <span className="tag">{item.category.group}</span>
            <span className="tag">{item.category.subgroup}</span>
          </div>
          <div className="price">
            €{getLatestPrice(item.prices)} 
            <span className="price-date">({getLatestDate(item.prices)})</span>
          </div>
        </div>
      ))}
    </div>
  );
};

export default ItemList;
